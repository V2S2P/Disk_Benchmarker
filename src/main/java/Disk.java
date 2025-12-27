import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class Disk {
    private final Path basePath;
    private final Path randomFile;
    private final Path zeroFile;

    public Disk(Path basePath) {
        this.basePath = basePath;
        this.randomFile = basePath.resolve("random.bin");
        this.zeroFile = basePath.resolve("zero.bin");
    }

    public void createTestFiles() throws IOException {
        Files.createDirectories(basePath);

        createEmptyFile(randomFile);
        createEmptyFile(zeroFile);
    }

    public void createEmptyFile(Path file) throws IOException {
        Files.deleteIfExists(file);
        Files.createFile(file);
        System.out.println("Creating empty files " + file);
    }

    public void deleteTestFiles() throws IOException {
        Files.delete(randomFile);
        Files.delete(zeroFile);
        System.out.println("Deleted empty files " + randomFile + " and " + zeroFile);
    }

    public long writeData(Path file, DataPattern pattern, long testSize) throws IOException {
        final int blockSize = 1024 * 1024; // 1 MB
        byte[] buffer = new byte[blockSize];

        long written = 0;
        long start = System.nanoTime(); // Records time from an arbitrary point to an endpoint (in nanoseconds)

        try (FileChannel channel = FileChannel.open(
                file,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            while (written < testSize) {
                int bytesToWrite = (int) Math.min(blockSize, testSize - written);

                if (pattern == DataPattern.RANDOM) {
                    ThreadLocalRandom.current().nextBytes(buffer); // Random number generator, placed into our created byte array (buffer)
                }
                // Zero pattern needs no action
                channel.write(ByteBuffer.wrap(buffer, 0, bytesToWrite));
                written += bytesToWrite;
            }
            channel.force(true); // Ensure data hits disk
        }
        return System.nanoTime() - start; // Takes the time now, and subtracts the start time from it.
    }

    public Path getRandomFile() {
        return randomFile;
    }

    public Path getZeroFile() {
        return zeroFile;
    }
}
/*
Using Path instead of File.
Encapsulating file naming.
Keeping logic out of Main.
 */