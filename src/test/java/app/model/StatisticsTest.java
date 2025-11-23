package app.model;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link Statistics} model class.
 * Focuses on validating XML annotations and structure.
 */
class StatisticsTest {
    private final XmlMapper xmlMapper = new XmlMapper();

    @Test
    @DisplayName("Should serialize to XML with correct root and item names")
    void testXmlSerializationStructure() throws Exception {
        StatsItem item1 = new StatsItem("Genre A", 10);
        StatsItem item2 = new StatsItem("Genre B", 20);

        Statistics statistics = new Statistics(List.of(item1, item2));

        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);

        String xmlOutput = xmlMapper.writeValueAsString(statistics);

        // 1. Check root element exists
        assertThat(xmlOutput).contains("<statistics>");

        // 2. Check that items are NOT wrapped in an extra list tag
        assertThat(xmlOutput).doesNotContain("<items>");

        // 3. Check that individual elements are named "item"
        assertThat(xmlOutput).contains("<item>");

        // 4. Verify data presence
        assertThat(xmlOutput).contains("Genre A")
                .contains("10");

        // 5. Ensure the closing tag exists (for non-empty objects)
        assertThat(xmlOutput).contains("</statistics>");
    }

    @Test
    @DisplayName("Should handle empty list correctly (Self-closing tag)")
    void testEmptyListSerialization() throws Exception {
        Statistics statistics = new Statistics(List.of());
        String xmlOutput = xmlMapper.writeValueAsString(statistics);

        // Self-closing tag "<statistics/>" for empty objects
        assertThat(xmlOutput).contains("<statistics/>");

        // Ensure no items are present
        assertThat(xmlOutput).doesNotContain("<item>");
    }
}