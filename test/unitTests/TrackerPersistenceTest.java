package unitTests;

import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import appDomain.ReportGenerator;
import appDomain.ReportMode;
import appDomain.ReportWriter;
import appDomain.TrackerApplication;
import appDomain.TrackerArguments;
import appDomain.TrackerRepository;
import implementations.TrackerData;

/**
 * JUnit 4 tests covering CLI parsing, report generation ({@code -pf}, {@code -pl},
 * {@code -po}), output file redirection ({@code -f}), and binary serialization
 * persistence ({@code repository.ser}) across multiple runs.
 */
public class TrackerPersistenceTest
{
    /** Provides isolated temporary files and directories cleaned up after each test. */
    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Writes the provided lines to a temporary file and returns its path.
     *
     * @param name  the filename inside the temporary folder
     * @param lines text lines to write
     * @return path to the newly created file
     * @throws IOException if writing fails
     */
    private Path writeTempFile(String name, List<String> lines) throws IOException
    {
        Path file = tempFolder.newFile(name).toPath();
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    /** Loading a missing repository file returns a fresh empty TrackerData. */
    @Test
    public void testLoad_missingFile_returnsEmptyTrackerData() throws Exception
    {
        Path repoPath = tempFolder.getRoot().toPath().resolve("missing.ser");
        TrackerRepository repository = new TrackerRepository(repoPath);

        TrackerData data = repository.load();

        assertNotNull(data);
        assertTrue(data.getTree().isEmpty());
        assertTrue(data.getRecords().isEmpty());
    }

    /** Loading a corrupted repository file throws IOException instead of failing silently. */
    @Test(expected = IOException.class)
    public void testLoad_corruptedFile_throwsIOException() throws Exception
    {
        Path repoPath = writeTempFile("corrupt.ser", List.of("not a serialized stream"));
        TrackerRepository repository = new TrackerRepository(repoPath);

        repository.load();
    }

    /** Saving and reloading preserves BST ordering, filenames, line numbers, and frequencies. */
    @Test
    public void testMultiRunPersistence_accumulatesAcrossFiles() throws Exception
    {
        Path log1 = writeTempFile("log1.txt", List.of(
            "QTR-4821 timeout",
            "ZLD-1934 disk full",
            "KXP-7752 retry",
            "QTR-4821 timeout again",
            "ZLD-1934 disk full again"
        ));
        Path one = writeTempFile("one.txt", List.of(
            "ZLD-1934 third occurrence"
        ));
        Path repoPath = tempFolder.getRoot().toPath().resolve("repository.ser");
        Path outReport = tempFolder.getRoot().toPath().resolve("report.txt");

        TrackerApplication app = new TrackerApplication(
            new TrackerRepository(repoPath),
            new ReportGenerator(),
            new ReportWriter()
        );

        app.run(new TrackerArguments(log1, ReportMode.FILES, null));
        assertTrue(Files.exists(repoPath));

        app.run(new TrackerArguments(one, ReportMode.FREQUENCIES, outReport));
        List<String> lines = Files.readAllLines(outReport, StandardCharsets.UTF_8);

        assertEquals(3, lines.size());
        assertEquals(
            "KXP-7752 -> [" + log1.getFileName() + ": 3] (Frequency: 1)",
            lines.get(0)
        );
        assertEquals(
            "ZLD-1934 -> [" + log1.getFileName() + ": 2, 5] [" + one.getFileName() + ": 1] (Frequency: 3)",
            lines.get(1)
        );
        assertEquals(
            "QTR-4821 -> [" + log1.getFileName() + ": 1, 4] (Frequency: 2)",
            lines.get(2)
        );
    }

    /** Verifies -pf uses in-order traversal and lists each filename once per error code. */
    @Test
    public void testReportGenerator_filesMode_inorderAndUniqueFilenames() throws Exception
    {
        Path logA = writeTempFile("a.txt", List.of("QTR-4821 err", "CVD-2054 err", "QTR-4821 repeat"));
        TrackerData data = new TrackerData();
        data.processFile(logA.toString());

        String report = new ReportGenerator().generate(data, ReportMode.FILES);
        String[] lines = report.strip().split("\\R");

        assertEquals(2, lines.length);
        assertTrue(lines[0].startsWith("CVD-2054 -> ["));
        assertTrue(lines[1].startsWith("QTR-4821 -> ["));
        assertFalse(lines[1].contains(", "));
    }

    /** Verifies -pl uses pre-order traversal with grouped line numbers per file. */
    @Test
    public void testReportGenerator_locationsMode_preorder() throws Exception
    {
        Path logA = writeTempFile("a.txt", List.of("MNB-6048 root", "CVD-2054 left", "ZLD-1934 right", "MNB-6048 again"));
        TrackerData data = new TrackerData();
        data.processFile(logA.toString());

        String report = new ReportGenerator().generate(data, ReportMode.LOCATIONS);
        String[] lines = report.strip().split("\\R");

        assertEquals(3, lines.length);
        assertTrue(lines[0].startsWith("MNB-6048 -> ["));
        assertTrue(lines[0].endsWith(": 1, 4]"));
        assertTrue(lines[1].startsWith("CVD-2054 -> ["));
        assertTrue(lines[2].startsWith("ZLD-1934 -> ["));
    }

    /** Verifies valid CLI argument parsing with and without -f output redirection. */
    @Test
    public void testArgumentsParse_validForms()
    {
        TrackerArguments consoleArgs = TrackerArguments.parse(new String[] { "log1.txt", "-pf" });
        assertEquals(ReportMode.FILES, consoleArgs.getReportMode());
        assertFalse(consoleArgs.hasOutputFile());

        TrackerArguments fileArgs = TrackerArguments.parse(new String[] { "log1.txt", "-po", "-freport.txt" });
        assertEquals(ReportMode.FREQUENCIES, fileArgs.getReportMode());
        assertTrue(fileArgs.hasOutputFile());
        assertEquals("report.txt", fileArgs.getOutputPath().toString());
    }

    /** Rejects invalid report flag. */
    @Test(expected = IllegalArgumentException.class)
    public void testArgumentsParse_invalidFlag_throws()
    {
        TrackerArguments.parse(new String[] { "log1.txt", "-px" });
    }

    /** Rejects -f flag with no destination filename. */
    @Test(expected = IllegalArgumentException.class)
    public void testArgumentsParse_emptyOutputFlag_throws()
    {
        TrackerArguments.parse(new String[] { "log1.txt", "-po", "-f" });
    }

    /** Missing input file throws IOException and leaves any existing repository untouched. */
    @Test
    public void testRun_missingInputFile_doesNotCreateOrModifyRepository() throws Exception
    {
        Path missingLog = tempFolder.getRoot().toPath().resolve("does_not_exist.txt");
        Path repoPath = tempFolder.getRoot().toPath().resolve("repository.ser");
        TrackerApplication app = new TrackerApplication(
            new TrackerRepository(repoPath),
            new ReportGenerator(),
            new ReportWriter()
        );

        try
        {
            app.run(new TrackerArguments(missingLog, ReportMode.FILES, null));
            fail("Expected IOException for missing input file");
        }
        catch (IOException expected)
        {
            assertFalse(Files.exists(repoPath));
        }
    }
}