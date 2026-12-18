package appDomain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import implementations.BSTree;
import implementations.ErrorRecord;
import implementations.TrackerData;
import utilities.Iterator;

/**
 * Generates formatted text reports from {@link TrackerData} using the
 * traversal iterators provided by {@link BSTree}.
 */
public class ReportGenerator
{
    /**
     * Generates the full report string for the requested {@link ReportMode}.
     *
     * @param data the tracker data holding the BST and metadata records
     * @param mode the traversal and output format mode
     * @return the formatted multi-line report string
     * @throws IllegalArgumentException if {@code data} or {@code mode} is null
     * @throws IllegalStateException    if an error code in the BST has no matching {@link ErrorRecord}
     */
    public String generate(TrackerData data, ReportMode mode)
    {
        if (data == null || mode == null)
        {
            throw new IllegalArgumentException("TrackerData and ReportMode must not be null.");
        }

        BSTree tree = data.getTree();
        HashMap<String, ErrorRecord> records = data.getRecords();
        Iterator iterator = selectIterator(tree, mode);

        StringBuilder report = new StringBuilder();
        String lineSeparator = System.lineSeparator();

        while (iterator.hasNext())
        {
            String errorCode = iterator.next();
            ErrorRecord record = records.get(errorCode);
            if (record == null)
            {
                throw new IllegalStateException(
                    "Missing metadata record for error code '" + errorCode + "'."
                );
            }

            report.append(formatEntry(mode, errorCode, record)).append(lineSeparator);
        }

        return report.toString();
    }
    
    /**
     * Creates a new {@link ReportGenerator} instance.
     */
    public ReportGenerator()
    {
    }

    /**
     * Selects the BST traversal iterator required by the given report mode.
     *
     * @param tree the BST containing unique error codes
     * @param mode the report mode
     * @return an iterator traversing the tree in the required order
     */
    private Iterator selectIterator(BSTree tree, ReportMode mode)
    {
        switch (mode)
        {
            case FILES:
                return tree.inorderIterator();
            case LOCATIONS:
                return tree.preorderIterator();
            case FREQUENCIES:
                return tree.postorderIterator();
            default:
                throw new IllegalArgumentException("Unsupported report mode: " + mode);
        }
    }

    /**
     * Formats a single error code and its metadata according to the report mode.
     *
     * @param mode      the report mode
     * @param errorCode the error code string
     * @param record    the occurrence metadata for the error code
     * @return a formatted single-line entry
     */
    private String formatEntry(ReportMode mode, String errorCode, ErrorRecord record)
    {
        LinkedHashMap<String, List<Integer>> grouped = groupOccurrencesByFile(record);

        switch (mode)
        {
            case FILES:
                return errorCode + " -> [" + String.join(", ", grouped.keySet()) + "]";
            case LOCATIONS:
                return errorCode + " ->" + formatLocations(grouped);
            case FREQUENCIES:
                return errorCode + " ->" + formatLocations(grouped)
                    + " (Frequency: " + record.getFrequency() + ")";
            default:
                throw new IllegalArgumentException("Unsupported report mode: " + mode);
        }
    }

    /**
     * Groups parallel filename and line-number lists from an {@link ErrorRecord}
     * by filename while preserving insertion and line order.
     *
     * @param record the error record to group
     * @return an ordered map of filename to its list of line numbers
     * @throws IllegalStateException if filename and line-number list sizes do not match
     */
    private LinkedHashMap<String, List<Integer>> groupOccurrencesByFile(ErrorRecord record)
    {
        ArrayList<String> files = record.getFilenames();
        ArrayList<Integer> lines = record.getLineNumbers();

        if (files.size() != lines.size())
        {
            throw new IllegalStateException(
                "Corrupted ErrorRecord for '" + record.getErrorCode()
                + "': filename and line-number counts do not match."
            );
        }

        LinkedHashMap<String, List<Integer>> grouped = new LinkedHashMap<>();
        for (int i = 0; i < files.size(); i++)
        {
            grouped.computeIfAbsent(files.get(i), key -> new ArrayList<>())
                   .add(lines.get(i));
        }

        return grouped;
    }

    /**
     * Formats grouped file occurrences as {@code " [file: 1, 2] [other: 3]"}.
     *
     * @param grouped ordered map of filenames to line numbers
     * @return formatted location blocks prefixed with a single space each
     */
    private String formatLocations(LinkedHashMap<String, List<Integer>> grouped)
    {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<Integer>> entry : grouped.entrySet())
        {
            sb.append(" [").append(entry.getKey()).append(": ");
            List<Integer> lineNumbers = entry.getValue();
            for (int i = 0; i < lineNumbers.size(); i++)
            {
                if (i > 0)
                {
                    sb.append(", ");
                }
                sb.append(lineNumbers.get(i));
            }
            sb.append(']');
        }
        return sb.toString();
    }
}