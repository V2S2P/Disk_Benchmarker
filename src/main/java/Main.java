import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception{
        if(args.length != 1){
            System.err.println("Usage: java DiskBenchmarker <path>");
            System.exit(1);
        }
        Path targetPath = Paths.get(args[0]);
        System.out.println("Creating test files in: " + targetPath.toAbsolutePath());

        Disk disk = new Disk(targetPath);
        // Step 1: Create empty test files.
        disk.createTestFiles();

        long testSize = 1024L * 1024 * 1024; // 1 GB of data to test
        long nanos = disk.writeData(disk.getZeroFile(), DataPattern.ZERO,testSize);
        double seconds = nanos / 1_000_000_000.0;
        System.out.printf("Zero write speed: %.2f MB/s%n",testSize / (1024.0 * 1024) / seconds);

        // Step 3: Delete files and clean up directory.
        disk.deleteTestFiles();

    }
}
