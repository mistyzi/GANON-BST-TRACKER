package implementations;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Stores information about an error code found in log files.
 * <p>
 * Each record contains a unique error code and keeps track of
 * the filenames and line numbers where the error appears.
 * Multiple occurrences of the same error can be recorded,
 * including occurrences across different log files.
 * </p>
 *
 * <p>
 * This class implements Serializable so error records can be
 * saved and restored between program executions.
 * </p>
 */
public class ErrorRecord implements Serializable {

    /** Version identifier used for serialization compatibility. */
    private static final long serialVersionUID = 1L;

    /** The unique error code associated with this record. */
    private String errorCode;

    /** Stores the filename for each occurrence of the error. */
    private ArrayList<String> filenames;

    /** Stores the line number for each occurrence of the error. */
    private ArrayList<Integer> lineNumbers;

    /**
     * Creates a new error record with the given error code.
     * The filename and line number lists are initialized as empty
     * and will be updated when occurrences are found.
     *
     * @param errorCode the error code to store
     */
    public ErrorRecord(String errorCode) {
        this.errorCode = errorCode;
        this.filenames = new ArrayList<>();
        this.lineNumbers = new ArrayList<>();
    }

    /**
     * Records a new occurrence of the error.
     * The filename and line number are added to their respective
     * lists at matching positions.
     *
     * @param filename the name of the file containing the error
     * @param lineNumber the line number where the error was found
     */
    public void addOccurrence(String filename, int lineNumber) {
        filenames.add(filename);
        lineNumbers.add(lineNumber);
    }

    /**
     * Returns the error code associated with this record.
     *
     * @return the stored error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Returns the list of filenames where the error occurred.
     * A filename may appear multiple times if the error occurs
     * more than once in the same file.
     *
     * @return the list of filenames
     */
    public ArrayList<String> getFilenames() {
        return filenames;
    }

    /**
     * Returns the line numbers where the error occurred.
     * Each line number corresponds to a filename at the
     * same position in the filename list.
     *
     * @return the list of line numbers
     */
    public ArrayList<Integer> getLineNumbers() {
        return lineNumbers;
    }

    /**
     * Returns the total number of recorded error occurrences.
     * The frequency is determined by the number of stored
     * line numbers.
     *
     * @return the total number of occurrences
     */
    public int getFrequency() {
        return lineNumbers.size();
    }
}