package app.service;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Collects and aggregates statistics from data objects.
 * <p>
 * This class maintains a thread-safe counter map and provides methods to
 * process files either sequentially or in parallel.
 */
public class StatsCollector {
    /**
     * Thread-safe map storing the frequency of each key (e.g., genre or author).
     */
    private final Map<String, Integer> counters = new ConcurrentHashMap<>();

    /**
     * Default constructor.
     */
    public StatsCollector() {
    }

    /**
     * Increments the count for a specific key.
     * Safe for concurrent use.
     *
     * @param key the key to increment (e.g., "Action")
     */
    public void incrementCounter(String key) {
        if (key != null) {
            counters.merge(key, 1, Integer::sum);
        }
    }

    /**
     * Retrieves the map of collected statistics.
     *
     * @return a map where keys are the items and values are their occurrence counts
     */
    public Map<String, Integer> getCounters() {
        return counters;
    }

    /**
     * Collects statistics from a list of files using a single thread (helper method).
     *
     * @param <T>               the type of object being parsed
     * @param jsonFiles         the list of JSON files to process
     * @param clazz             the class of the object type T
     * @param parser            the parser instance to use
     * @param incrementConsumer the consumer logic to update stats for each item
     */
    public static <T> void collectStatistics(
            List<File> jsonFiles,
            Class<T> clazz,
            JsonProcessor parser,
            Consumer<T> incrementConsumer
    ) {
        for (File file : jsonFiles) {
            try {
                parser.parseJsonArray(file, clazz, incrementConsumer);
            } catch (Exception e) {
                System.err.printf("Error processing file %s: %s\n", file.getAbsolutePath(), e);
            }
        }
    }

    /**
     * Merges the counts from another StatsCollector into this one.
     * Useful for aggregating results from parallel threads.
     *
     * @param other the other StatsCollector to merge data from
     */
    public void merge(StatsCollector other) {
        other.getCounters().forEach((key, value) ->
                                            counters.merge(key, value, Integer::sum)
        );
    }
}