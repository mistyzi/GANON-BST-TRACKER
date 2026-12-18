package appDomain;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Outputs generated Tracker reports either to standard output or to a file
 * when the {@code -f<output.txt>} option is supplied.
 */
public class ReportWriter
{
    /**
     * Writes the report content to {@code outputPath} if non-null, or prints it
     * to {@link System#out} otherwise.
     *
     * @param content    the formatted report text
     * @param outputPath destination file path, or {@code null} for console output
     * @throws IOException if writing to the destination file fails
     */
    public void write(String content, Path outputPath) throws IOException
    {
        if (outputPath == null)
        {
            System.out.print(content);
            return;
        }

        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent))
        {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8))
        {
            writer.write(content);
        }
    }
    
    /**
     * Creates a new {@link ReportWriter} instance.
     */
    public ReportWriter()
    {
    }
}