import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter directory path for test files: ");
        Path targetPath = Paths.get(scanner.nextLine()); // Retrieve path

        System.out.print("Enter size to write in GB: ");
        double sizeGB = scanner.nextDouble();
        long testSize = (long) (sizeGB * 1024 * 1024 * 1024); // Convert GB to bytes

        Disk disk = new Disk(targetPath);
        disk.createTestFiles();

        System.out.println("Enter data to test with:\n1 (zero)\n2 (random)\n3 (both)");
        int input = scanner.nextInt();

        if (input == 1 || input == 3) {
            runWriteTest(disk, disk.getZeroFile(), DataPattern.ZERO, testSize);
        }

        if (input == 2 || input == 3) {
            runWriteTest(disk, disk.getRandomFile(), DataPattern.RANDOM, testSize);
        }

        disk.deleteTestFiles();
        scanner.close();
    }

    private static void runWriteTest(Disk disk, Path file, DataPattern pattern, long testSize) throws Exception {
        long nanos = disk.writeData(file, pattern, testSize); // Time taken to write data (in nanoseconds)
        double seconds = nanos / 1_000_000_000.0; // Convert nanoseconds to seconds
        double mbps = testSize / (1024.0 * 1024) / seconds; // Calculating write speed in MB/s

        System.out.printf("%s write: %.2f seconds, %.2f MB/s%n",
                pattern.name().toLowerCase(), seconds, mbps);
    }
}
/*
What sizeGB represents

sizeGB is how many gigabytes the user wants to write

Example:

sizeGB = 2.5

Why multiply by 1024 * 1024 * 1024?

Computers measure storage in powers of 2:

Unit	Conversion
1 KB	1024 bytes
1 MB	1024 KB
1 GB	1024 MB

So:

1 GB = 1024 × 1024 × 1024 bytes

Example

If the user enters:

sizeGB = 1.5


Then:

testSize = 1.5 × 1024 × 1024 × 1024
         ≈ 1,610,612,736 bytes
 */

/*
What testSize actually is
long testSize = (long) (sizeGB * 1024 * 1024 * 1024);


After this line:

➡ testSize is in BYTES

Even though the user typed GB, you immediately converted it to bytes.

What (1024.0 * 1024) represents
1024 * 1024 = 1,048,576


That number is:

➡ bytes per megabyte (MB)

So:

1 MB = 1,048,576 bytes

So what does this do?
testSize / (1024.0 * 1024)


Since:

testSize = bytes

(1024 × 1024) = bytes per MB

This becomes:

bytes ÷ (bytes per MB) = MB


✅ Result is in megabytes (MB)
 */
