package unitTests;

import java.io.IOException;

import implementations.TrackerData;
import implementations.ErrorRecord;

/**
 * Tests the file processing and error tracking functionality
 * of the TrackerData class.
 * <p>
 * This test processes two sample log files and displays
 * the error codes, filenames, line numbers, and frequencies
 * stored in the tracker.
 * </p>
 *
 * <p>
 * It also displays the BST size to help verify that
 * duplicate error codes are not inserted as separate nodes.
 * </p>
 */
public class TrackerTest {

    /**
     * Runs the tracker test using two sample log files.
     * <p>
     * The program processes log1.txt and log2.txt, then
     * displays the stored error information and BST size.
     * Any file reading errors are caught and displayed.
     * </p>
     *
     * @param args command-line arguments, not used in this test
     */
    public static void main(String[] args) {

        TrackerData tracker = new TrackerData();

        try {
            tracker.processFile("log1.txt");
            tracker.processFile("log2.txt");

            for (String code : tracker.getRecords().keySet()) {

                ErrorRecord record = tracker.getRecords().get(code);

                System.out.println("Error: " + record.getErrorCode());
                System.out.println("Files: " + record.getFilenames());
                System.out.println("Lines: " + record.getLineNumbers());
                System.out.println("Frequency: " + record.getFrequency());
                System.out.println();
            }

            System.out.println("BST Size: " + tracker.getTree().size());

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}