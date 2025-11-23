package app;

import app.model.Anime;
import app.service.JsonProcessor;
import app.service.StatsCollector;
import app.service.XmlReportWriter;
import app.util.ParallelUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Entry point of the Anime Statistics Application.
 * <p>
 * This application parses a collection of JSON files containing anime data,
 * calculates statistics based on a user-provided criteria (e.g., author, genre),
 * and outputs the results as an XML report.
 */
public class Main {
    /**
     * Registry of available extraction functions based on supported criteria keys.
     * Maps a string criteria (e.g., "genre") to a function that retrieves that property from an Anime object.
     */
    private static final Map<String, Function<Anime, Object>> EXTRACTORS = Map.of(
            "author", Anime::getAuthor,
            "genres", Anime::getGenres,
            "year", Anime::getYear
    );

    /**
     * The prefix for the generated report filename.
     * The specific criteria (e.g., "author") and extension will be appended to this string.
     */
    private static final String REPORT_FILENAME_BASE = "anime_stats_by_";

    /**
     * Shared instance of the JSON parser.
     * Used to discover and parse JSON files from the input directory.
     */
    private static final JsonProcessor parser = new JsonProcessor();

    /**
     * The default number of threads to use for parallel processing
     * if the user does not specify a thread count argument.
     */
    private static final int DEFAULT_THREAD_COUNT = 4;

    /**
     * The main execution method.
     * <p>
     * Validates command-line arguments, configures the execution environment,
     * and triggers the report generation process.
     *
     * @param args command-line arguments: [folder path] [criteria] [optional: thread count]
     */
    public static void main(String[] args) {
        try {
            List<String> possibleCriteria = new ArrayList<>(EXTRACTORS.keySet());

            if (args.length < 2 || args.length > 3) {
                throw new IllegalArgumentException(
                        String.format(
                                """
                                        Usage: java -jar target/anime-statistics-cli-1.0-SNAPSHOT.jar \
                                        <folder> <criteria> [threadCount]
                                          folder: path to folder with JSON files
                                          criteria: %s
                                          threadCount: number of threads (optional, default: 4)
                                        """,
                                String.join("|", possibleCriteria)
                        )
                );
            }

            File folder = new File(args[0]);
            if (!folder.exists() || !folder.isDirectory()) {
                throw new IllegalArgumentException("Folder does not exist or is not a directory: "
                                                           + folder.getAbsolutePath());
            }

            String criteria = args[1];
            if (!possibleCriteria.contains(criteria)) {
                throw new IllegalArgumentException("Invalid criteria: " + criteria);
            }

            int threadCount;
            if (args.length == 3) {
                threadCount = Integer.parseInt(args[2]);
                if (threadCount < 1) {
                    throw new IllegalArgumentException("Thread count must be at least 1");
                }
            } else {
                threadCount = DEFAULT_THREAD_COUNT;
            }

            List<File> jsonFiles = JsonProcessor.listJsonFiles(folder);
            if (jsonFiles.isEmpty()) {
                throw new IllegalArgumentException("No JSON files found inside folder: " + folder.getAbsolutePath());
            }
            System.out.printf("Found %d JSON files\n", jsonFiles.size());
            System.out.printf("Use %d thread(s) for processing\n", threadCount);
            File reportFile = generateAnimeReport(jsonFiles, criteria, threadCount);
            if (reportFile != null) {
                System.out.printf("Report generated successfully: '%s'\n", reportFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return;
        }
    }

    /**
     * Orchestrates the report generation workflow.
     * <p>
     * 1. Finds all JSON files in the target folder. <p>
     * 2. Collects statistics using single or multithreaded processing. <p>
     * 3. Serializes the results into an XML file.
     *
     * @param jsonFiles   source data
     * @param criteria    the attribute to analyze (author, genres, year)
     * @param threadCount the number of threads to use for processing
     */
    public static File generateAnimeReport(List<File> jsonFiles, String criteria, int threadCount) {
        // calculations
        List<List<File>> batches = ParallelUtils.splitFilesIntoBatches(jsonFiles, threadCount);
        Function<List<File>, StatsCollector> batchProcessor = createAnimeBatchProcessor(criteria);
        List<Future<StatsCollector>> futures = ParallelUtils.processInParallel(batches, threadCount, batchProcessor);
        StatsCollector finalCollector = ParallelUtils.mergeFutures(futures, (c1, c2) -> {
            c1.merge(c2);
            return c1;
        }, new StatsCollector());

        // xml report
        Map<String, Integer> statistics = finalCollector.getCounters();
        if (statistics.isEmpty()) {
            throw new IllegalArgumentException("No valid data found in JSON files");
        }
        return XmlReportWriter.writeStatisticsToXml(statistics, REPORT_FILENAME_BASE + criteria);
    }

    /**
     * Creates a batch processor function for a specific criteria.
     * <p>
     * The returned function takes a list of files and returns a {@link StatsCollector}
     * populated with data extracted according to the criteria.
     *
     * @param criteria the criteria to extract (e.g., "genres")
     * @return a function that processes a list of files into a StatsCollector
     */
    private static Function<List<File>, StatsCollector> createAnimeBatchProcessor(String criteria) {
        return batch -> {
            StatsCollector collector = new StatsCollector();
            Consumer<Anime> consumer = getAnimeConsumer(criteria, collector);
            StatsCollector.collectStatistics(batch, Anime.class, parser, consumer);
            return collector;
        };
    }

    /**
     * Factory method to create a consumer that updates a specific collector.
     *
     * @param criteria       the criteria to extract
     * @param statsCollector the collector to update
     * @return a Consumer for Anime objects
     */
    private static Consumer<Anime> getAnimeConsumer(String criteria, StatsCollector statsCollector) {
        return anime -> processAnime(anime, criteria, statsCollector);
    }

    /**
     * Extracts the value corresponding to the criteria from an anime object
     * and updates the statistics collector.
     *
     * @param anime          the anime object to process
     * @param criteria       the key to look up in the EXTRACTORS map
     * @param statsCollector the collector to increment
     */
    private static void processAnime(Anime anime, String criteria, StatsCollector statsCollector) {
        Object value = EXTRACTORS.get(criteria).apply(anime);
        if (value instanceof List<?> list) {
            for (Object item : list) statsCollector.incrementCounter(item.toString().toLowerCase());
        } else if (value != null) {
            statsCollector.incrementCounter(value.toString());
        }
    }
}