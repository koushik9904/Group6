package UserExamples;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * STPDataLoader — Historical Spatio-Temporal Pattern Loader
 *
 * <p>Loads pre-computed historical pickup/dropoff counts from a flat text file and
 * computes a normalised STP ratio for each (hexAddr, timeSlot) pair.
 *
 * <p><b>Input file format (tab or space separated, one row per entry):</b>
 * <pre>
 *   hexAddr  timeSlot  pickupCount  dropoffCount
 *   8826a9a121fffff  0  120  40
 *   8826a9a121fffff  1  98   35
 *   ...
 * </pre>
 * Lines starting with {@code #} are treated as comments and skipped.
 *
 * <p><b>Time slot alignment:</b> {@code timeSlot} indices must match the indices
 * produced by {@link TemporalUtils#findTimeIntervalIndex(long)} — i.e. a 5-minute
 * resolution with {@code numOfTimeIntervalsPerDay = 288}.
 *
 * <p><b>Computation (per timeSlot, across all regions):</b>
 * <ol>
 *   <li>raw(hexAddr, t) = pickups − lambda × dropoffs</li>
 *   <li>Compute maxRaw(t) = max over all regions of raw(·, t)</li>
 *   <li>stpRatio(hexAddr, t) = raw / maxRaw   (0.0 if maxRaw == 0)</li>
 *   <li>Clamp to [0.0, 1.0] — only positive boosts are applied</li>
 * </ol>
 */
public class STPDataLoader {

    /**
     * Outer key: hexAddr (H3 resolution-8 string).
     * Inner key: timeSlot index.
     * Value: normalised, clamped STP ratio in [0.0, 1.0].
     */
    private final Map<String, Map<Integer, Double>> stpRatio = new HashMap<>();

    /**
     * Whether data was loaded successfully.  When false, {@link #getRatio} always
     * returns 0.0, making the hybrid weight identical to the base MCF weight.
     */
    private boolean dataLoaded = false;

    /**
     * Construct a loader, read the file, and pre-compute all STP ratios.
     *
     * @param filePath path to the STP input file
     * @param lambda   same lambda used in the main weight formula (default 0.8)
     */
    public STPDataLoader(String filePath, double lambda) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[STPDataLoader] WARNING: STP file not found at '" + filePath
                    + "'. All STP ratios will be 0.0 (no STP correction applied).");
            return;
        }

        // ------------------------------------------------------------------ //
        // Pass 1: read raw values
        // ------------------------------------------------------------------ //
        // rawMap[hexAddr][timeSlot] = pickups - lambda * dropoffs
        Map<String, Map<Integer, Double>> rawMap = new HashMap<>();
        // maxRaw[timeSlot] = max raw value across all hexAddrs for that slot
        Map<Integer, Double> maxRawPerSlot = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                // Accept tab or whitespace as delimiter
                String[] parts = line.split("\\s+");
                if (parts.length < 4) {
                    System.err.println("[STPDataLoader] Skipping malformed line " + lineNumber
                            + ": '" + line + "'");
                    continue;
                }
                try {
                    String hexAddr = parts[0];
                    int timeSlot   = Integer.parseInt(parts[1]);
                    double pickups  = Double.parseDouble(parts[2]);
                    double dropoffs = Double.parseDouble(parts[3]);

                    double raw = pickups - lambda * dropoffs;

                    rawMap.computeIfAbsent(hexAddr, k -> new HashMap<>())
                          .put(timeSlot, raw);

                    // Track per-slot maximum (only positive raws matter for boost)
                    double currentMax = maxRawPerSlot.getOrDefault(timeSlot, 0.0);
                    if (raw > currentMax) {
                        maxRawPerSlot.put(timeSlot, raw);
                    }

                } catch (NumberFormatException e) {
                    System.err.println("[STPDataLoader] Parse error on line " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[STPDataLoader] ERROR reading STP file: " + e.getMessage());
            return;
        }

        // ------------------------------------------------------------------ //
        // Pass 2: normalise and clamp
        // ------------------------------------------------------------------ //
        for (Map.Entry<String, Map<Integer, Double>> outerEntry : rawMap.entrySet()) {
            String hexAddr = outerEntry.getKey();
            Map<Integer, Double> slotMap = outerEntry.getValue();
            Map<Integer, Double> normMap = new HashMap<>();

            for (Map.Entry<Integer, Double> innerEntry : slotMap.entrySet()) {
                int    timeSlot = innerEntry.getKey();
                double raw      = innerEntry.getValue();
                double maxRaw   = maxRawPerSlot.getOrDefault(timeSlot, 0.0);

                double ratio;
                if (maxRaw == 0.0) {
                    // Fix Issue 1: avoid divide-by-zero
                    ratio = 0.0;
                } else {
                    ratio = raw / maxRaw;
                }

                // Fix Issue 2: clamp to [0.0, 1.0] — only positive boosts,
                // prevents W_hybrid from ever being reduced below W_mcf.
                ratio = Math.max(0.0, Math.min(1.0, ratio));

                normMap.put(timeSlot, ratio);
            }
            stpRatio.put(hexAddr, normMap);
        }

        dataLoaded = true;
        System.out.println("[STPDataLoader] Loaded STP data for " + stpRatio.size()
                + " regions from '" + filePath + "'.");
    }

    /**
     * Returns the pre-computed, normalised STP ratio for a region and time slot.
     *
     * <p>Returns 0.0 when:
     * <ul>
     *   <li>The STP file was not found or could not be parsed</li>
     *   <li>No entry exists for the given {@code hexAddr}</li>
     *   <li>No entry exists for the given {@code timeSlot} within that region</li>
     * </ul>
     * A return value of 0.0 means the hybrid weight equals the base MCF weight
     * (no correction applied).
     *
     * @param hexAddr  H3 resolution-8 hex address of the region
     * @param timeSlot time-slot index (same indexing as TemporalUtils)
     * @return STP ratio in [0.0, 1.0]
     */
    public double getRatio(String hexAddr, int timeSlot) {
        if (!dataLoaded) {
            return 0.0;
        }
        Map<Integer, Double> slotMap = stpRatio.get(hexAddr);
        if (slotMap == null) {
            return 0.0;
        }
        return slotMap.getOrDefault(timeSlot, 0.0);
    }

    /** @return true if data was successfully loaded from file */
    public boolean isDataLoaded() {
        return dataLoaded;
    }
}
