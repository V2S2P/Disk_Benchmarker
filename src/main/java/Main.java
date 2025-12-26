import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        // Ask for path
        System.out.print("Enter directory path for test files: ");
        String pathInput = scanner.nextLine();
        Path targetPath = Paths.get(pathInput);
        System.out.println("Creating test files in: " + targetPath.toAbsolutePath());

        // Ask for test size
        System.out.print("Enter size to write in GB: ");
        double sizeGB = scanner.nextDouble();
        long testSize = (long) (sizeGB * 1024 * 1024 * 1024); // Convert GB -> bytes

        Disk disk = new Disk(targetPath);

        disk.createTestFiles();

        // --- Zero data test ---
        long nanosZero = disk.writeData(disk.getZeroFile(), DataPattern.ZERO, testSize);
        double secondsZero = nanosZero / 1_000_000_000.0;
        System.out.printf("Zero write: %.2f seconds, %.2f MB/s%n",
                secondsZero, testSize / (1024.0 * 1024) / secondsZero);

        // --- Random data test ---
        long nanosRandom = disk.writeData(disk.getRandomFile(), DataPattern.RANDOM, testSize);
        double secondsRandom = nanosRandom / 1_000_000_000.0;
        System.out.printf("Random write: %.2f seconds, %.2f MB/s%n",
                secondsRandom, testSize / (1024.0 * 1024) / secondsRandom);

        // Step 3: Delete files and clean up directory.
        disk.deleteTestFiles();

        scanner.close();

    }
}
