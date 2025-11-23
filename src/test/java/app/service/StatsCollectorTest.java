package app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link StatsCollector} service class.
 * Tests thread-safe counter operations, merging, and concurrent access.
 */
class StatsCollectorTest {
    private StatsCollector collector;

    @BeforeEach
    void setUp() {
        collector = new StatsCollector();
    }

    /**
     * Tests incrementing a single counter.
     */
    @Test
    void testIncrementSingleCounter() {
        collector.incrementCounter("Action");

        assertThat(collector.getCounters())
                .hasSize(1)
                .containsEntry("Action", 1);
    }

    /**
     * Tests incrementing the same counter multiple times.
     */
    @Test
    void testIncrementSameCounterMultipleTimes() {
        collector.incrementCounter("Drama");
        collector.incrementCounter("Drama");
        collector.incrementCounter("Drama");

        assertThat(collector.getCounters())
                .hasSize(1)
                .containsEntry("Drama", 3);
    }

    /**
     * Tests incrementing multiple different counters.
     */
    @Test
    void testIncrementMultipleDifferentCounters() {
        collector.incrementCounter("Action");
        collector.incrementCounter("Drama");
        collector.incrementCounter("Comedy");

        assertThat(collector.getCounters())
                .hasSize(3)
                .containsEntry("Action", 1)
                .containsEntry("Drama", 1)
                .containsEntry("Comedy", 1);
    }

    /**
     * Tests that null keys are safely ignored.
     */
    @ParameterizedTest
    @NullSource
    void testIncrementWithNullKey(String nullKey) {
        collector.incrementCounter(nullKey);

        assertThat(collector.getCounters()).isEmpty();
    }

    /**
     * Tests getting counters returns empty map initially.
     */
    @Test
    void testGetCountersInitiallyEmpty() {
        assertThat(collector.getCounters()).isEmpty();
    }

    /**
     * Tests merging two collectors with non-overlapping keys.
     */
    @Test
    void testMergeNonOverlappingCollectors() {
        collector.incrementCounter("Action");
        collector.incrementCounter("Drama");

        StatsCollector other = new StatsCollector();
        other.incrementCounter("Comedy");
        other.incrementCounter("Romance");

        collector.merge(other);

        assertThat(collector.getCounters())
                .hasSize(4)
                .containsEntry("Action", 1)
                .containsEntry("Drama", 1)
                .containsEntry("Comedy", 1)
                .containsEntry("Romance", 1);
    }

    /**
     * Tests merging two collectors with overlapping keys.
     */
    @Test
    void testMergeOverlappingCollectors() {
        collector.incrementCounter("Action");
        collector.incrementCounter("Action");
        collector.incrementCounter("Drama");

        StatsCollector other = new StatsCollector();
        other.incrementCounter("Action");
        other.incrementCounter("Comedy");

        collector.merge(other);

        assertThat(collector.getCounters())
                .hasSize(3)
                .containsEntry("Action", 3)
                .containsEntry("Drama", 1)
                .containsEntry("Comedy", 1);
    }

    /**
     * Tests merging with an empty collector.
     */
    @Test
    void testMergeWithEmptyCollector() {
        collector.incrementCounter("Action");

        StatsCollector empty = new StatsCollector();
        collector.merge(empty);

        assertThat(collector.getCounters())
                .hasSize(1)
                .containsEntry("Action", 1);
    }

    /**
     * Tests merging into an empty collector.
     */
    @Test
    void testMergeIntoEmptyCollector() {
        StatsCollector other = new StatsCollector();
        other.incrementCounter("Action");
        other.incrementCounter("Drama");

        collector.merge(other);

        assertThat(collector.getCounters())
                .hasSize(2)
                .containsEntry("Action", 1)
                .containsEntry("Drama", 1);
    }

    /**
     * Tests concurrent increments from multiple threads.
     */
    @Test
    void testConcurrentIncrements() throws InterruptedException {
        int threadCount = 10;
        int incrementsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < incrementsPerThread; j++) {
                        collector.incrementCounter("ConcurrentKey");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(collector.getCounters())
                .containsEntry("ConcurrentKey", threadCount * incrementsPerThread);
    }

    /**
     * Tests concurrent increments with different keys.
     */
    @Test
    void testConcurrentIncrementsMultipleKeys() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    collector.incrementCounter("Key" + threadId);
                    collector.incrementCounter("Key" + threadId);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(collector.getCounters()).hasSize(threadCount);
        collector.getCounters().forEach((key, count) ->
                                                assertEquals(2, count, "Each key should have count of 2")
        );
    }

    /**
     * Tests that getCounters returns the actual map (not a copy).
     */
    @Test
    void testGetCountersReturnsLiveMap() {
        collector.incrementCounter("Test");

        Map<String, Integer> counters = collector.getCounters();
        assertThat(counters).containsEntry("Test", 1);

        collector.incrementCounter("Test");
        assertThat(counters).containsEntry("Test", 2);
    }

    /**
     * Tests incrementing counters with various string keys.
     */
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "Action", "Sci-Fi", "123", "Special!@#"})
    void testIncrementWithVariousKeys(String key) {
        collector.incrementCounter(key);

        assertThat(collector.getCounters()).containsKey(key);
    }

    /**
     * Tests large number of unique keys.
     */
    @Test
    void testLargeNumberOfUniqueKeys() {
        int keyCount = 10000;

        IntStream.range(0, keyCount)
                .forEach(i -> collector.incrementCounter("Key" + i));

        assertThat(collector.getCounters()).hasSize(keyCount);
    }

    /**
     * Tests merging multiple collectors in sequence.
     */
    @Test
    void testChainedMerge() {
        StatsCollector c1 = new StatsCollector();
        c1.incrementCounter("A");

        StatsCollector c2 = new StatsCollector();
        c2.incrementCounter("B");

        StatsCollector c3 = new StatsCollector();
        c3.incrementCounter("C");

        collector.merge(c1);
        collector.merge(c2);
        collector.merge(c3);

        assertThat(collector.getCounters())
                .hasSize(3)
                .containsKeys("A", "B", "C");
    }
}