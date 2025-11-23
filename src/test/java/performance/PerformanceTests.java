package performance;

import app.Main;
import app.service.JsonProcessor;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Performance benchmark tests. This test is designed to measure the execution time of the application
 * with different thread counts.
 */
public class PerformanceTests {
    /**
     * Runs a performance comparison using 1, 2, 4, and 8 threads.
     * Prints a formatted table of execution times to the console.
     * <p>
     * Note: This test requires a real "data/big_tests" folder with JSON files in the project root.
     * If the folder is missing, the test skips execution to avoid failure.
     */
    @Test
    @Tag("benchmark")
    void runPerformanceComparison() {
        // Arrange: Check if the data folder exists (folder containing large datasets)
        File folder = new File("data/big_tests");
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.printf("Skipping benchmark: %s folder not found. ", folder.getAbsolutePath());
            return;
        }

        // Find all JSON files for processing
        List<File> jsonFiles = JsonProcessor.listJsonFiles(folder);
        if (jsonFiles.isEmpty()) {
            System.out.printf("Skipping benchmark: No JSON files found in '%s' folder. ", folder.getAbsolutePath());
            return;
        }

        String criteria = "genres";
        int[] threadOptions = {1, 2, 4, 8}; // Thread counts to test

        System.out.println("\n================= PERFORMANCE BENCHMARK =================");
        System.out.printf("Files to process: %d\n", jsonFiles.size());
        System.out.printf("Criteria: %s\n", criteria);
        System.out.println("----------------------------------------------------------");
        System.out.printf("%-15s | %-15s\n", "Threads", "Time (ms)");
        System.out.println("----------------------------------------------------------");

        for (int threads : threadOptions) {
            long start = System.currentTimeMillis();
            assertDoesNotThrow(() -> Main.generateAnimeReport(jsonFiles, criteria, threads));
            long duration = System.currentTimeMillis() - start;
            System.out.printf("%-15d | %-15d\n", threads, duration);
            System.gc();
        }
        System.out.println("==========================================================\n");
    }
}