package app;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @TempDir
    Path tempDir;

    // Variables to capture console output
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUpStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);

        deleteReportFile("anime_stats_by_author.xml");
        deleteReportFile("anime_stats_by_genres.xml");
        deleteReportFile("anime_stats_by_year.xml");
    }

    private void deleteReportFile(String filename) {
        File file = new File(filename);
        if (file.exists()) {
            file.delete();
        }
    }

    private static final String SAMPLE_ANIME_JSON = """
            [
                { "title": "A", "author": "Author1", "genres": "Action", "score": 9.0, "year": 2020 }
            ]
            """;

    @Test
    void testMainWithValidArguments() throws Exception {
        // Arrange: Create a real JSON file in the temp directory
        Path jsonFile = tempDir.resolve("anime.json");
        Files.writeString(jsonFile, SAMPLE_ANIME_JSON);
        String[] args = {tempDir.toString(), "author", "1"};

        // Act: Run the main method
        Main.main(args);

        // Assert
        // 1. Verify standard output contains success messages
        String output = outContent.toString();
        assertThat(output).contains("Found 1 JSON files");
        assertThat(output).contains("Report generated successfully");

        // 2. Verify the report file was actually created on disk
        File report = new File("anime_stats_by_author.xml");
        assertTrue(report.exists(), "Report file should be created");
    }

    @Test
    void testMainWithInsufficientArguments() {
        // Arrange: Arguments missing required criteria
        String[] args = {tempDir.toString()};

        // Act
        Main.main(args);

        // Assert
        String errorOutput = errContent.toString();

        assertThat(errorOutput).contains("Usage:");
    }

    @Test
    void testMainWithInvalidFolder() {
        // Arrange: Folder that doesn't exist
        String[] args = {"non_existent_folder", "author"};

        // Act
        Main.main(args);

        // Assert
        String errorOutput = errContent.toString();
        assertThat(errorOutput).contains("Folder does not exist");
    }

    @Test
    void testMainWithInvalidCriteria() throws Exception {
        // Arrange: Valid file but invalid criteria "rating"
        Path jsonFile = tempDir.resolve("anime.json");
        Files.writeString(jsonFile, SAMPLE_ANIME_JSON);
        String[] args = {tempDir.toString(), "rating"};

        // Act
        Main.main(args);

        // Assert
        String errorOutput = errContent.toString();
        assertThat(errorOutput).contains("Invalid criteria: rating");
    }

    @Test
    void testMainWithInvalidThreadCount() throws Exception {
        // Arrange: Negative thread count
        Path jsonFile = tempDir.resolve("anime.json");
        Files.writeString(jsonFile, SAMPLE_ANIME_JSON);
        String[] args = {tempDir.toString(), "author", "-5"};

        // Act
        Main.main(args);

        // Assert
        String errorOutput = errContent.toString();
        assertThat(errorOutput).contains("Thread count must be at least 1");
    }

    @Test
    void testMainWithEmptyFolder() {
        // Arrange: Valid directory but no JSON files inside
        String[] args = {tempDir.toString(), "author"};

        // Act
        Main.main(args);

        // Assert
        String errorOutput = errContent.toString();
        assertThat(errorOutput).contains("No JSON files found");
    }
}