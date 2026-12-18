package appDomain;

import java.io.IOException;

/**
 * Entry point for the CPRG 304 Assignment 3 Tracker command-line application.
 * <p>
 * Usage: {@code java -jar Tracker.jar <input.txt> -pf|-pl|-po [-f<output.txt>]}
 * </p>
 */
public class Tracker
{
    /**
     * Private constructor to prevent instantiation of this utility entry-point class.
     */
    private Tracker()
    {
    }

    /**
     * Parses command-line arguments and runs the Tracker application, printing
     * user-friendly error messages instead of raw stack traces on failure.
     *
     * @param args command-line arguments: {@code <input.txt> -pf|-pl|-po [-f<output.txt>]}
     */
    public static void main(String[] args)
    {
        try
        {
            TrackerArguments arguments = TrackerArguments.parse(args);
            TrackerApplication application = new TrackerApplication();
            application.run(arguments);
        }
        catch (IllegalArgumentException e)
        {
            System.err.println("Argument error: " + e.getMessage());
            System.exit(1);
        }
        catch (IOException | ClassNotFoundException e)
        {
            System.err.println("Tracker error: " + e.getMessage());
            System.exit(1);
        }
        catch (IllegalStateException e)
        {
            System.err.println("Data error: " + e.getMessage());
            System.exit(1);
        }
    }
}