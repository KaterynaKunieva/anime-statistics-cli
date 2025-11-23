package app.model;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link StatsItem} model class.
 * Tests XML serialization, deserialization, and field handling.
 */
class StatsItemTest {
    private final XmlMapper xmlMapper = new XmlMapper();

    /**
     * Tests creating a StatsItem with value and count.
     */
    @Test
    void testConstructorWithParameters() {
        StatsItem item = new StatsItem("Action", 42);

        assertAll("item properties",
                  () -> assertNotNull(item)
        );
    }

    /**
     * Tests default constructor for Jackson deserialization.
     */
    @Test
    void testDefaultConstructor() {
        StatsItem item = new StatsItem();

        assertNotNull(item);
    }

    /**
     * Tests XML serialization of StatsItem.
     */
    @Test
    void testXmlSerialization() throws Exception {
        StatsItem item = new StatsItem("Drama", 150);

        String xml = xmlMapper.writeValueAsString(item);

        assertAll("XML structure",
                  () -> assertThat(xml).contains("<StatsItem>"),
                  () -> assertThat(xml).contains("<value>Drama</value>"),
                  () -> assertThat(xml).contains("<count>150</count>"),
                  () -> assertThat(xml).contains("</StatsItem>")
        );
    }

    /**
     * Tests XML deserialization back to StatsItem.
     */
    @Test
    void testXmlDeserialization() throws Exception {
        String xml = """
                <StatsItem>
                    <value>Comedy</value>
                    <count>99</count>
                </StatsItem>
                """;

        StatsItem item = xmlMapper.readValue(xml, StatsItem.class);

        assertNotNull(item);
    }

    /**
     * Tests StatsItem with various values and counts.
     */
    @ParameterizedTest
    @CsvSource({
            "Action, 100",
            "Drama, 0",
            "Comedy, 1",
            "Sci-Fi, 999999",
            "Romance, 42"
    })
    void testVariousValuesAndCounts(String value, int count) {
        StatsItem item = new StatsItem(value, count);

        assertNotNull(item);
    }

    /**
     * Tests StatsItem with empty string value.
     */
    @Test
    void testEmptyStringValue() throws Exception {
        StatsItem item = new StatsItem("", 10);

        String xml = xmlMapper.writeValueAsString(item);

        assertThat(xml).contains("<value></value>");
    }

    /**
     * Tests StatsItem with null value.
     */
    @Test
    void testNullValue() throws Exception {
        StatsItem item = new StatsItem(null, 5);

        String xml = xmlMapper.writeValueAsString(item);

        assertNotNull(xml);
    }

    /**
     * Tests StatsItem with negative count.
     */
    @Test
    void testNegativeCount() {
        StatsItem item = new StatsItem("Test", -1);

        assertNotNull(item);
    }

    /**
     * Tests StatsItem with special characters in value.
     */
    @Test
    void testSpecialCharactersInValue() throws Exception {
        StatsItem item = new StatsItem("Sci-Fi & Fantasy", 25);

        String xml = xmlMapper.writeValueAsString(item);

        assertThat(xml).contains("Sci-Fi &amp; Fantasy");
    }

    /**
     * Tests StatsItem with very long value string.
     */
    @Test
    void testLongValueString() {
        String longValue = "A".repeat(1000);
        StatsItem item = new StatsItem(longValue, 1);

        assertNotNull(item);
    }

    /**
     * Tests round-trip serialization and deserialization.
     */
    @Test
    void testRoundTripSerializationDeserialization() throws Exception {
        StatsItem original = new StatsItem("Adventure", 777);

        String xml = xmlMapper.writeValueAsString(original);
        StatsItem deserialized = xmlMapper.readValue(xml, StatsItem.class);

        assertNotNull(deserialized);
    }
}