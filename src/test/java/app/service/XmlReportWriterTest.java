package app.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class XmlReportWriterTest {
    @Test
    @DisplayName("Should create a valid XML file with correct content")
    void writeStatisticsToXml_ShouldCreateValidFile(@TempDir Path tempDir) throws IOException {
        // Arrange: Prepare sample statistics data
        Map<String, Integer> stats = Map.of(
                "Action", 10,
                "Comedy", 5
        );

        // Define the report base name.
        String reportName = tempDir.resolve("test_report").toString();

        // Act: Execute the writing logic
        File result = XmlReportWriter.writeStatisticsToXml(stats, reportName);

        // Assert: Verify file existence and properties
        assertThat(result).isNotNull();
        assertThat(result).exists();
        assertThat(result).isFile();
        assertThat(result.getName()).endsWith(".xml");

        // Verify XML content structure
        String content = Files.readString(result.toPath());

        // Check for root element and data items
        assertThat(content).contains("<statistics>")
                .contains("<value>Action</value>")
                .contains("<count>10</count>")
                .contains("<value>Comedy</value>")
                .contains("<count>5</count>");
    }

    @Test
    @DisplayName("Should sort items by count in descending order")
    void writeStatisticsToXml_ShouldSortByCountDescending(@TempDir Path tempDir) throws IOException {
        // Arrange: Input map with mixed counts
        Map<String, Integer> stats = Map.of(
                "LeastPopular", 1,
                "MostPopular", 100,
                "Average", 50
        );

        String reportName = tempDir.resolve("sorted_report").toString();

        // Act
        File result = XmlReportWriter.writeStatisticsToXml(stats, reportName);
        String content = Files.readString(result.toPath());

        // Assert: Verify order
        int indexHigh = content.indexOf("MostPopular");
        int indexMid = content.indexOf("Average");
        int indexLow = content.indexOf("LeastPopular");

        // "MostPopular" should appear before "Average"
        assertThat(indexHigh).isLessThan(indexMid);
        // "Average" should appear before "LeastPopular"
        assertThat(indexMid).isLessThan(indexLow);
    }
}