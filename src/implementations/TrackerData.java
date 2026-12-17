package implementations;

import java.io.Serializable;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Processes log files and organizes error information.
 * <p>
 * This class reads log files line by line and searches for error
 * codes matching the required format. Each unique error code is
 * inserted into a Binary Search Tree (BST).
 * </p>
 *
 * <p>
 * A HashMap is used alongside the BST to store additional
 * information about each error, including filenames, line numbers,
 * and the total number of occurrences.
 * </p>
 *
 * <p>
 * This class implements Serializable so the BST and its associated
 * error records can be saved and restored between executions.
 * </p>
 */
public class TrackerData implements Serializable {

    /** Version identifier used for serialization compatibility. */
    private static final long serialVersionUID = 1L;

    /** Stores unique error codes in a Binary Search Tree. */
    private BSTree tree;

    /** Maps each error code to its corresponding error record. */
    private HashMap<String, ErrorRecord> records;

    /**
     * Creates a new tracker with an empty BST and HashMap.
     * These structures are used to organize and store
     * error information collected from log files.
     */
    public TrackerData() {
        tree = new BSTree();
        records = new HashMap<>();
    }

    /**
     * Reads a log file and processes any error codes found.
     * <p>
     * Each line is checked for error codes matching the
     * XXX-1234 format. New error codes are inserted into
     * the BST and added to the HashMap.
     * </p>
     *
     * <p>
     * If an error code already exists, its record is updated
     * with the current filename and line number instead of
     * creating a duplicate entry.
     * </p>
     *
     * @param filename the name or path of the log file to process
     * @throws IOException if the file cannot be opened or read
     */
    public void processFile(String filename) throws IOException {

        BufferedReader reader = new BufferedReader(
                new FileReader(filename));

        Pattern pattern = Pattern.compile("[A-Z]{3}-\\d{4}");

        String line;
        int lineNumber = 0;

        try {
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                Matcher matcher = pattern.matcher(line);

                while (matcher.find()) {
                    String errorCode = matcher.group();

                    if (!records.containsKey(errorCode)) {
                        ErrorRecord record = new ErrorRecord(errorCode);
                        records.put(errorCode, record);
                        tree.add(errorCode);
                    }

                    records.get(errorCode)
                           .addOccurrence(filename, lineNumber);
                }
            }
        } finally {
            reader.close();
        }
    }

    /**
     * Returns the BST containing all unique error codes
     * collected from the processed log files.
     *
     * @return the binary search tree containing error codes
     */
    public BSTree getTree() {
        return tree;
    }

    /**
     * Returns the HashMap containing the error records.
     * Each error code is associated with an ErrorRecord
     * containing its filenames, line numbers, and frequency.
     *
     * @return the HashMap of error codes and their records
     */
    public HashMap<String, ErrorRecord> getRecords() {
        return records;
    }
}