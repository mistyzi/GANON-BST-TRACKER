package appDomain;

/**
 * Defines the supported report modes and their corresponding command-line
 * flags for the error-code Tracker application.
 */
public enum ReportMode
{
    /** In-order report listing each error code and unique filenames. */
    FILES("-pf"),

    /** Pre-order report listing each error code, filenames, and line numbers. */
    LOCATIONS("-pl"),

    /** Post-order report listing each error code, filenames, line numbers, and frequency. */
    FREQUENCIES("-po");

    /** Command-line flag associated with this report mode. */
    private final String flag;

    /**
     * Constructs a report mode mapped to the specified CLI flag.
     *
     * @param flag the command-line option string
     */
    ReportMode(String flag)
    {
        this.flag = flag;
    }

    /**
     * Returns the command-line flag representing this mode.
     *
     * @return the CLI flag string
     */
    public String getFlag()
    {
        return flag;
    }

    /**
     * Resolves a command-line option flag into its corresponding {@link ReportMode}.
     *
     * @param flag the flag supplied at the command line
     * @return the matching {@link ReportMode}
     * @throws IllegalArgumentException if the flag is null or unsupported
     */
    public static ReportMode fromFlag(String flag)
    {
        if (flag == null)
        {
            throw new IllegalArgumentException("Report option cannot be null.");
        }

        for (ReportMode mode : values())
        {
            if (mode.flag.equals(flag))
            {
                return mode;
            }
        }

        throw new IllegalArgumentException(
            "Invalid report option '" + flag + "'. Expected -pf, -pl, or -po."
        );
    }
}