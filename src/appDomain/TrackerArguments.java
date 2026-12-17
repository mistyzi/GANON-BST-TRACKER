package appDomain;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Parses and validates command-line arguments supplied to the Tracker
 * application.
 * <p>
 * Expected format: {@code <input.txt> -pf|-pl|-po [-f<output.txt>]}
 * </p>
 */
public class TrackerArguments
{
    /** Prefix for the optional output-redirection argument. */
    private static final String OUTPUT_FLAG_PREFIX = "-f";

    /** Path to the input log file to scan. */
    private final Path inputPath;

    /** Selected report traversal and formatting mode. */
    private final ReportMode reportMode;

    /** Optional output file path for report redirection, or {@code null} for console output. */
    private final Path outputPath;

    /**
     * Creates a validated immutable container of parsed command-line options.
     *
     * @param inputPath  the input log file path
     * @param reportMode the requested report mode
     * @param outputPath the output file path, or {@code null} to print to stdout
     */
    public TrackerArguments(Path inputPath, ReportMode reportMode, Path outputPath)
    {
        this.inputPath = inputPath;
        this.reportMode = reportMode;
        this.outputPath = outputPath;
    }

    /**
     * Parses raw command-line arguments into a validated {@link TrackerArguments}
     * object.
     *
     * @param args command-line arguments in order:
     *             {@code <input.txt> -pf|-pl|-po [-f<output.txt>]}
     * @return a validated {@link TrackerArguments} instance
     * @throws IllegalArgumentException if arguments are missing, extra, or malformed
     */
    public static TrackerArguments parse(String[] args)
    {
        if (args == null || (args.length != 2 && args.length != 3))
        {
            throw new IllegalArgumentException(
                "Usage: java -jar Tracker.jar <input.txt> -pf|-pl|-po [-f<output.txt>]"
            );
        }

        if (args[0] == null || args[0].isBlank())
        {
            throw new IllegalArgumentException("Input file path cannot be blank.");
        }

        Path input = Paths.get(args[0].trim());
        ReportMode mode = ReportMode.fromFlag(args[1] == null ? null : args[1].trim());
        Path output = null;

        if (args.length == 3)
        {
            String outputArg = args[2];
            if (outputArg == null || !outputArg.startsWith(OUTPUT_FLAG_PREFIX))
            {
                throw new IllegalArgumentException(
                    "Invalid optional argument '" + outputArg + "'. Expected -f<output.txt>."
                );
            }

            String filename = outputArg.substring(OUTPUT_FLAG_PREFIX.length()).trim();
            if (filename.isEmpty())
            {
                throw new IllegalArgumentException(
                    "Output filename is missing after '-f'. Expected -f<output.txt>."
                );
            }

            output = Paths.get(filename);
        }

        return new TrackerArguments(input, mode, output);
    }

    /**
     * Returns the path to the input log file.
     *
     * @return the input file path
     */
    public Path getInputPath()
    {
        return inputPath;
    }

    /**
     * Returns the requested report mode.
     *
     * @return the {@link ReportMode}
     */
    public ReportMode getReportMode()
    {
        return reportMode;
    }

    /**
     * Returns the output file path for redirection, or {@code null} if output
     * should be written to standard output.
     *
     * @return the output file path, or {@code null}
     */
    public Path getOutputPath()
    {
        return outputPath;
    }

    /**
     * Indicates whether report output should be redirected to a file.
     *
     * @return {@code true} if an output path was supplied, {@code false} otherwise
     */
    public boolean hasOutputFile()
    {
        return outputPath != null;
    }
}