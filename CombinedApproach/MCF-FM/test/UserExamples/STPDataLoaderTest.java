package UserExamples;

import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class STPDataLoaderTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private File tempStpFile;

    @Before
    public void setUp() throws IOException {
        tempStpFile = tempFolder.newFile("stp_data_test.txt");
    }

    @Test
    public void testSTPNormalizationAndClamping() throws IOException {
        // Prepare test data with some values that will produce positive and negative raws
        // lambda = 0.5 for easy math in this test
        // format: hexAddr timeSlot pickups dropoffs
        try (FileWriter writer = new FileWriter(tempStpFile)) {
            writer.write("# test comment\n");
            // Slot 0: max raw will be from hexA: 10 - 0.5*2 = 9
            writer.write("hexA 0 10 2\n");  // raw = 10 - 1 = 9
            writer.write("hexB 0 5 2\n");   // raw = 5 - 1 = 4 -> ratio = 4/9 = 0.444
            writer.write("hexC 0 1 10\n");  // raw = 1 - 5 = -4 -> ratio = -4/9 -> clamped to 0.0

            // Slot 1: max raw will be 0 (all negative)
            writer.write("hexA 1 1 10\n");  // raw = -4
            writer.write("hexB 1 2 20\n");  // raw = -8
        }

        STPDataLoader loader = new STPDataLoader(tempStpFile.getAbsolutePath(), 0.5);
        assertTrue("Loader should have loaded data", loader.isDataLoaded());

        // Slot 0 checks
        assertEquals("hexA slot 0 should be 1.0 (max)", 1.0, loader.getRatio("hexA", 0), 0.001);
        assertEquals("hexB slot 0 should be 4/9", 4.0 / 9.0, loader.getRatio("hexB", 0), 0.001);
        assertEquals("hexC slot 0 should be 0.0 (clamped from negative)", 0.0, loader.getRatio("hexC", 0), 0.001);

        // Slot 1 checks (Issue 1 & 2: maxRaw is 0 if all entries <= 0)
        assertEquals("hexA slot 1 should be 0.0 (maxRaw was 0)", 0.0, loader.getRatio("hexA", 1), 0.001);
        assertEquals("hexB slot 1 should be 0.0", 0.0, loader.getRatio("hexB", 1), 0.001);

        // Unknowns
        assertEquals("Unknown hex should return 0.0", 0.0, loader.getRatio("unknown", 0), 0.001);
        assertEquals("Unknown slot should return 0.0", 0.0, loader.getRatio("hexA", 999), 0.001);
    }

    @Test
    public void testMissingFileGracefulFallback() {
        STPDataLoader loader = new STPDataLoader("non_existent_file.txt", 0.8);
        assertFalse("Data should not be loaded", loader.isDataLoaded());
        assertEquals("Fallback ratio should be 0.0", 0.0, loader.getRatio("any", 0), 0.001);
    }
}
