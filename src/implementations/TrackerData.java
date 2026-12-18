package implementations;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.Serializable;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Processes log files and organizes error information.
 * <p>
 * This class reads log files line by line and extracts error codes from the
 * start of each line. Each unique error code is inserted into a Binary Search
 * Tree (BST), while filenames, line numbers, and frequencies are stored in a
 * {@link HashMap} keyed by error code.
 * </p>
 * <p>
 * Implements {@link Serializable} so both the BST and metadata map can be
 * persisted to and restored from {@code repository.ser}.
 * </p>
 */
public class TrackerData implements Serializable {

    /** Version identifier used for serialization compatibility. */
    private static final long serialVersionUID = 1L;

    /** Matches a leading error code with letters, a hyphen, and four digits. */
    private static final Pattern ERROR_CODE_PATTERN =
            Pattern.compile("^\\s*([A-Za-z]+-\\d{4})(?![A-Za-z0-9-])");

    /** Stores unique error codes in a Binary Search Tree. */
    private BSTree tree;

    /** Maps each error code to its corresponding error record. */
    private HashMap<String, ErrorRecord> records;

    /**
     * Creates a new tracker with an empty BST and HashMap.
     */
    public TrackerData() {
        tree = new BSTree();
        records = new HashMap<>();
    }

    /**
     * Reads a log file line by line and records each line's leading error code.
     * New codes are added to both the BST and the records map; existing codes
     * append the new filename and line number to their existing {@link ErrorRecord}.
     *
     * @param filename the name or path of the log file to process
     * @throws IOException if the file cannot be opened or read
     */
    public void processFile(String filename) throws IOException {
        String displayName = new File(filename).getName();
        int lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                Matcher matcher = ERROR_CODE_PATTERN.matcher(line);

                if (matcher.find()) {
                    String errorCode = matcher.group(1);

                    if (!records.containsKey(errorCode)) {
                        records.put(errorCode, new ErrorRecord(errorCode));
                        tree.add(errorCode);
                    }

                    records.get(errorCode).addOccurrence(displayName, lineNumber);
                }
            }
        }
    }

    /**
     * Returns the BST containing all unique error codes collected so far.
     *
     * @return the binary search tree containing error codes
     */
    public BSTree getTree() {
        return tree;
    }

    /**
     * Returns the map linking each error code to its {@link ErrorRecord}.
     *
     * @return the HashMap of error codes and their metadata records
     */
    public HashMap<String, ErrorRecord> getRecords() {
        return records;
    }
}