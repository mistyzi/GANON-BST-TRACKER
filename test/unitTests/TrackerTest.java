package unitTests;

import static org.junit.Assert.*;

import java.io.IOException;

import org.junit.Test;

import implementations.ErrorRecord;
import implementations.TrackerData;

/**
 * JUnit 4 tests verifying {@link TrackerData} file processing across the
 * sample {@code res/log1.txt} and {@code res/log2.txt} log files.
 */
public class TrackerTest {

    /**
     * Processes {@code res/log1.txt} and {@code res/log2.txt} and confirms
     * unique BST storage, normalized filenames, and accumulated frequencies.
     *
     * @throws IOException if either sample log file cannot be read
     */
    @Test
    public void testProcessSampleLogs_accumulatesWithoutDuplicateNodes() throws IOException {
        TrackerData tracker = new TrackerData();
        tracker.processFile("res/log1.txt");
        tracker.processFile("res/log2.txt");

        assertFalse(tracker.getTree().isEmpty());
        assertEquals(tracker.getTree().size(), tracker.getRecords().size());

        ErrorRecord qtr = tracker.getRecords().get("QTR-4821");
        assertNotNull(qtr);
        assertTrue(qtr.getFilenames().contains("log1.txt"));
        assertTrue(qtr.getFilenames().contains("log2.txt"));
        assertEquals(9, qtr.getFrequency());
    }
}