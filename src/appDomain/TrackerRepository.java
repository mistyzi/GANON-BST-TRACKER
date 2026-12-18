package appDomain;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import implementations.TrackerData;

/**
 * Handles binary serialization and deserialization of {@link TrackerData}
 * to and from disk (defaulting to {@code repository.ser}).
 */
public class TrackerRepository
{
    /** Default serialized repository filename in the working directory. */
    public static final String DEFAULT_REPOSITORY_FILE = "repository.ser";

    /** File path used to persist the serialized {@link TrackerData}. */
    private final Path repositoryPath;

    /**
     * Creates a repository pointing to the default {@code repository.ser} file.
     */
    public TrackerRepository()
    {
        this(Paths.get(DEFAULT_REPOSITORY_FILE));
    }

    /**
     * Creates a repository pointing to the specified file path.
     *
     * @param repositoryPath path to the serialized repository file
     * @throws IllegalArgumentException if {@code repositoryPath} is null
     */
    public TrackerRepository(Path repositoryPath)
    {
        if (repositoryPath == null)
        {
            throw new IllegalArgumentException("Repository path cannot be null.");
        }
        this.repositoryPath = repositoryPath;
    }

    /**
     * Loads previously persisted {@link TrackerData} if the repository file
     * exists, or returns a new empty {@link TrackerData} instance otherwise.
     *
     * @return the restored or newly created {@link TrackerData}
     * @throws IOException            if the file cannot be read or contains invalid data
     * @throws ClassNotFoundException if a serialized class definition cannot be found
     */
    public TrackerData load() throws IOException, ClassNotFoundException
    {
        if (!Files.exists(repositoryPath))
        {
            return new TrackerData();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(repositoryPath))))
        {
            Object obj = ois.readObject();
            if (!(obj instanceof TrackerData))
            {
                throw new IOException(
                    "Repository file '" + repositoryPath + "' does not contain valid TrackerData."
                );
            }
            return (TrackerData) obj;
        }
    }

    /**
     * Serializes the given {@link TrackerData} to the repository file.
     * Writes to a temporary file first and replaces the target file only after
     * serialization finishes, preventing corruption on partial writes.
     *
     * @param data the {@link TrackerData} to persist
     * @throws IOException              if serialization or file replacement fails
     * @throws IllegalArgumentException if {@code data} is null
     */
    public void save(TrackerData data) throws IOException
    {
        if (data == null)
        {
            throw new IllegalArgumentException("TrackerData to save cannot be null.");
        }

        Path parent = repositoryPath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent))
        {
            Files.createDirectories(parent);
        }

        Path tempFile = Files.createTempFile(parent, "repository-", ".tmp");
        try
        {
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(tempFile))))
            {
                oos.writeObject(data);
            }
            Files.move(tempFile, repositoryPath, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e)
        {
            Files.deleteIfExists(tempFile);
            throw e;
        }
    }

    /**
     * Returns the path to the backing repository file.
     *
     * @return the repository file path
     */
    public Path getRepositoryPath()
    {
        return repositoryPath;
    }
}