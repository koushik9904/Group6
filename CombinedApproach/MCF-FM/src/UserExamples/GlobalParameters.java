package UserExamples;

import java.time.LocalDateTime;

/**
 * The default parameters shared with the whole program
 */
public class GlobalParameters {
    public static final int timeInterval = 5;
    public static final int timeHorizon = 20;
    public static final int numOfTimeIntervalsPerDay = 288;
    public static final int numOfIntersectionTimeIntervalPerDay = 48;
    public static final int cruising_threshold = 600;
    public static final int k = 6; // the size of neighbor layers
    public static final int n = 5; // the size of candidate regions
    public static final double gamma = -1.5;
    public static final double lambda = 0.8;
    public static final String region_file = "model/regions.txt";
    public static final String traffic_pattern_pred_file = "model/trafficPatternItem_pred_1_6.txt";
    public static final String pickup_pred_file = "model/pickup_pred_1_6.txt";
    public static final String dropoff_pred_file = "model/dropoff_pred_1_6.txt";
    public static final String intersectionResourceFile = "model/intersectionPickup_1_6_pred.txt";
    public static final LocalDateTime temporal_start_datetime = LocalDateTime.of(2016, 1, 1, 0, 0,0);
    public static final LocalDateTime temporal_end_datetime = LocalDateTime.of(2016, 7, 1, 0, 0, 0);

    // -----------------------------------------------------------------------
    // STP Hybrid Weight Parameters
    // -----------------------------------------------------------------------

    /**
     * Blending coefficient for the STP correction term.
     * W_hybrid = W_mcf * (1 + beta * STP_ratio)
     *
     * Set to 0.0 to disable STP correction entirely (pure MCF baseline).
     * Recommended range: 0.3 – 0.5 to avoid over-weighting historical data.
     *
     * Non-final so it can be overridden programmatically before simulation starts.
     */
    public static double beta = 1.5 ;

    // -----------------------------------------------------------------------
    // AAGWP (Anti-Herding) Parameters
    // -----------------------------------------------------------------------

    /**
     * AAGWP penalty: controls how strongly committed-agent count reduces a region's weight.
     * W'(region) = W(region) / (1 + gamma_penalty * committedCount)
     * 
     * gamma_penalty = 0.0 → pure MCF-FM baseline (no penalty)
     * gamma_penalty = 1.0 → default starting value
     */
    public static double gamma_penalty = 1.5;

    /**
     * Normalization factor for STP weights to prevent over-weighting.
     * Applied as: stp_normalized = stp_factor / (1 + normalization_factor)
     */
    public static double stp_normalization_factor = 0.5;

    /**
     * Weight for merging method 1 (AAGWP) with STP correction.
     * final_weight = alpha * normalized_stp_weight + (1 - alpha) * aagwp_weight
     */
    public static double alpha = 0.7;

    /**
     * Path to the STP historical demand file.
     * Format (tab/space separated):  hexAddr  timeSlot  pickupCount  dropoffCount
     * Time slots must use the same 5-minute resolution as numOfTimeIntervalsPerDay = 288.
     * HexAddr must be H3 resolution-8 strings matching those in region_file.
     * If the file does not exist, STP correction is silently disabled (beta has no effect).
     */
    public static final String stp_file = "model/stp_data.txt";
}
