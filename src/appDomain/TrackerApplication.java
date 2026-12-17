package appDomain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import implementations.TrackerData;

/**
 * Coordinates repository loading, log processing, report generation, report
 * output, and persistence for a single Tracker execution.
 */
public class TrackerApplication
{
    /** Persistence component responsible for {@code repository.ser}. */
    private final TrackerRepository repository;

    /** Formatter responsible for generating {@code -pf}, {@code -pl}, and {@code -po} reports. */
    private final ReportGenerator reportGenerator;

    /** Output writer targeting either stdout or a redirected report file. */
    private final ReportWriter reportWriter;

    /**
     * Creates a {@link TrackerApplication} wired with default collaborators.
     */
    public TrackerApplication()
    {
        this(new TrackerRepository(), new ReportGenerator(), new ReportWriter());
    }

    /**
     * Creates a {@link TrackerApplication} with explicitly supplied collaborators.
     *
     * @param repository      the repository store
     * @param reportGenerator the report generator
     * @param reportWriter    the report output writer
     */
    public TrackerApplication(
            TrackerRepository repository,
            ReportGenerator reportGenerator,
            ReportWriter reportWriter)
    {
        this.repository = repository;
        this.reportGenerator = reportGenerator;
        this.reportWriter = reportWriter;
    }

    /**
     * Executes one full Tracker workflow: validate input, load persisted state,
     * scan the log file, generate and write the report, and persist updated state.
     *
     * @param arguments validated command-line arguments
     * @throws IOException            if input reading, output writing, or persistence fails
     * @throws ClassNotFoundException if the serialized repository cannot be deserialized
     */
    public void run(TrackerArguments arguments) throws IOException, ClassNotFoundException
    {
        Path inputPath = arguments.getInputPath();
        if (!Files.exists(inputPath) || !Files.isRegularFile(inputPath))
        {
            throw new IOException("Input log file not found: " + inputPath);
        }

        TrackerData data = repository.load();
        data.processFile(inputPath.toString());

        String report = reportGenerator.generate(data, arguments.getReportMode());
        reportWriter.write(report, arguments.getOutputPath());
        repository.save(data);
    }
}