package app.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ParallelUtils} utility class.
 * Tests batch splitting, parallel processing, and result merging.
 */
class ParallelUtilsTest {
    @TempDir
    Path tempDir;

    /**
     * Tests splitting files into equal batches.
     */
    @Test
    void testSplitFilesIntoEqualBatches() throws IOException {
        List<File> files = createTestFiles(10);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 5);

        assertThat(batches)
                .hasSize(5)
                .allMatch(batch -> batch.size() == 2);
    }

    /**
     * Tests splitting files when batch count doesn't divide evenly.
     */
    @Test
    void testSplitFilesIntoUnevenBatches() throws IOException {
        List<File> files = createTestFiles(10);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 3);

        assertThat(batches).hasSize(3);
        assertThat(batches.get(0)).hasSize(4);
        assertThat(batches.get(1)).hasSize(4);
        assertThat(batches.get(2)).hasSize(2);
    }

    /**
     * Tests splitting fewer files than batch count.
     */
    @Test
    void testSplitFilesFewerThanBatchCount() throws IOException {
        List<File> files = createTestFiles(3);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 5);

        assertThat(batches).hasSize(3);
        batches.forEach(batch -> assertThat(batch).hasSize(1));
    }

    /**
     * Tests splitting empty file list.
     */
    @Test
    void testSplitEmptyFileList() {
        List<File> files = List.of();

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 3);

        assertThat(batches).isEmpty();
    }

    /**
     * Tests splitting with batch count of 1.
     */
    @Test
    void testSplitFilesWithSingleBatch() throws IOException {
        List<File> files = createTestFiles(5);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 1);

        assertThat(batches)
                .hasSize(1)
                .first()
                .asList()
                .hasSize(5);
    }

    /**
     * Tests that split batches contain all original files.
     */
    @Test
    void testSplitPreservesAllFiles() throws IOException {
        List<File> files = createTestFiles(15);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 4);

        List<File> allBatchedFiles = batches.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        assertThat(allBatchedFiles).containsExactlyInAnyOrderElementsOf(files);
    }

    /**
     * Tests parallel processing with simple batch processor.
     */
    @Test
    void testProcessInParallelSimple() {
        List<List<Integer>> batches = List.of(
                List.of(1, 2, 3),
                List.of(4, 5, 6),
                List.of(7, 8, 9)
        );

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                3,
                batch -> batch.stream().mapToInt(Integer::intValue).sum()
        );

        assertThat(futures).hasSize(3);
    }

    /**
     * Tests merging futures with sum operation.
     */
    @Test
    void testMergeFuturesWithSum() {
        List<List<Integer>> batches = List.of(
                List.of(1, 2, 3),
                List.of(4, 5),
                List.of(6, 7, 8, 9)
        );

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                3,
                batch -> batch.stream().mapToInt(Integer::intValue).sum()
        );

        Integer result = ParallelUtils.mergeFutures(
                futures,
                Integer::sum,
                0
        );

        assertEquals(45, result);
    }

    /**
     * Tests merging futures with string concatenation.
     */
    @Test
    void testMergeFuturesWithStringConcat() {
        List<List<String>> batches = List.of(
                List.of("A", "B"),
                List.of("C", "D"),
                List.of("E", "F")
        );

        List<Future<String>> futures = ParallelUtils.processInParallel(
                batches,
                3,
                batch -> String.join("", batch)
        );

        String result = ParallelUtils.mergeFutures(
                futures,
                (s1, s2) -> s1 + s2,
                ""
        );

        assertEquals("ABCDEF", result);
    }

    /**
     * Tests merging with null identity returns first result.
     */
    @Test
    void testMergeFuturesWithNullIdentity() {
        List<List<Integer>> batches = List.of(
                List.of(10),
                List.of(20)
        );

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                2,
                batch -> batch.get(0)
        );

        Integer result = ParallelUtils.mergeFutures(
                futures,
                Integer::sum,
                null
        );

        assertEquals(30, result);
    }

    /**
     * Tests processing empty batch list.
     */
    @Test
    void testProcessEmptyBatchList() {
        List<List<Integer>> batches = List.of();

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                4,
                batch -> batch.size()
        );

        assertThat(futures).isEmpty();
    }

    /**
     * Tests merging empty futures list returns identity.
     */
    @Test
    void testMergeEmptyFuturesList() {
        List<Future<Integer>> futures = List.of();

        Integer result = ParallelUtils.mergeFutures(
                futures,
                Integer::sum,
                100
        );

        assertEquals(100, result);
    }

    /**
     * Tests parallel processing with different thread counts.
     */
    @Test
    void testProcessWithVariousThreadCounts() {
        List<List<Integer>> batches = List.of(
                List.of(1, 2),
                List.of(3, 4),
                List.of(5, 6),
                List.of(7, 8)
        );

        for (int threadCount = 1; threadCount <= 4; threadCount++) {
            List<Future<Integer>> futures = ParallelUtils.processInParallel(
                    batches,
                    threadCount,
                    batch -> batch.stream().mapToInt(Integer::intValue).sum()
            );

            Integer result = ParallelUtils.mergeFutures(
                    futures,
                    Integer::sum,
                    0
            );

            assertEquals(36, result, "Should get same result regardless of thread count");
        }
    }

    /**
     * Tests that batch processor exceptions are handled.
     */
    @Test
    void testProcessWithExceptionInBatch() {
        List<List<Integer>> batches = List.of(
                List.of(1, 2),
                List.of(3, 4),
                List.of(5, 6)
        );

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                3,
                batch -> {
                    if (batch.contains(3)) {
                        throw new RuntimeException("Test exception");
                    }
                    return batch.stream().mapToInt(Integer::intValue).sum();
                }
        );

        Integer result = ParallelUtils.mergeFutures(
                futures,
                Integer::sum,
                0
        );

        assertNotNull(result);
    }

    /**
     * Tests splitting large number of files.
     */
    @Test
    void testSplitLargeNumberOfFiles() throws IOException {
        List<File> files = createTestFiles(1000);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 10);

        assertThat(batches).hasSize(10);

        int totalFiles = batches.stream()
                .mapToInt(List::size)
                .sum();

        assertEquals(1000, totalFiles);
    }

    /**
     * Tests that batches maintain file order.
     */
    @Test
    void testBatchesMaintainOrder() throws IOException {
        List<File> files = createTestFiles(6);

        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(files, 2);

        List<File> reconstructed = batches.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());

        assertThat(reconstructed).containsExactlyElementsOf(files);
    }

    /**
     * Tests parallel processing actually uses multiple threads.
     */
    @Test
    void testProcessInParallelUsesMultipleThreads() {
        List<List<Integer>> batches = IntStream.range(0, 10)
                .mapToObj(i -> List.of(i))
                .collect(Collectors.toList());

        List<String> threadNames = new ArrayList<>();

        List<Future<Integer>> futures = ParallelUtils.processInParallel(
                batches,
                4,
                batch -> {
                    synchronized (threadNames) {
                        threadNames.add(Thread.currentThread().getName());
                    }
                    return batch.get(0);
                }
        );

        ParallelUtils.mergeFutures(futures, Integer::sum, 0);

        long uniqueThreads = threadNames.stream().distinct().count();
        assertTrue(uniqueThreads > 1, "Should use multiple threads");
    }

    /**
     * Helper method to create test files.
     */
    private List<File> createTestFiles(int count) throws IOException {
        List<File> files = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Path file = tempDir.resolve("file" + i + ".txt");
            Files.writeString(file, "content");
            files.add(file.toFile());
        }
        return files;
    }
}