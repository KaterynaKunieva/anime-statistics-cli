package app.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BinaryOperator;
import java.util.function.Function;

/**
 * Utility class providing helper methods for parallel data processing.
 * <p>
 * Includes methods for splitting collections into batches, executing tasks
 * in an ExecutorService, and merging the results from Futures.
 */
public class ParallelUtils {
    /**
     * Splits a list of files into a specified number of batches.
     * Useful for dividing work among threads.
     *
     * @param files      the list of files to split
     * @param batchCount the desired number of batches (usually equal to thread count)
     * @return a list containing lists of files (the batches)
     */
    public static List<List<File>> splitFilesIntoBatches(List<File> files, int batchCount) {
        int batchSize = (int) Math.ceil((double) files.size() / batchCount);
        List<List<File>> batches = new ArrayList<>();
        for (int i = 0; i < files.size(); i += batchSize) {
            batches.add(files.subList(i, Math.min(i + batchSize, files.size())));
        }
        return batches;
    }

    /**
     * Submits a list of batches to be processed in parallel using a fixed thread pool.
     *
     * @param batches        the data batches to process
     * @param threadCount    the number of threads in the pool
     * @param batchProcessor a function that takes a batch and produces a result of type R
     * @param <T>            the type of elements in the batch
     * @param <R>            the result type produced by processing a batch
     * @return a list of Futures representing the pending results
     */
    public static <T, R> List<Future<R>> processInParallel(
            List<List<T>> batches,
            int threadCount,
            Function<List<T>, R> batchProcessor
    ) {
        List<Future<R>> futures = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (List<T> batch : batches) {
                futures.add(executor.submit(() -> batchProcessor.apply(batch)));
            }
        }
        return futures;
    }

    /**
     * Merges the results from a list of Futures into a single result.
     * <p>
     * This method blocks until all futures are completed.
     *
     * @param futures  the list of futures to retrieve results from
     * @param merger   a binary operator to combine two results (e.g., merging maps)
     * @param identity the initial value for the reduction (similar to Stream.reduce)
     * @param <R>      the type of the result
     * @return the final aggregated result
     */
    public static <R> R mergeFutures(List<Future<R>> futures, BinaryOperator<R> merger, R identity) {
        R result = identity;

        for (Future<R> future : futures) {
            try {
                R value = future.get();
                result = result == null ? value : merger.apply(result, value);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Thread was interrupted while waiting for future: " + e);
            } catch (ExecutionException e) {
                System.err.println("Exception occurred during future execution: " + e);
            }
        }

        return result;
    }
}