package app.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

/**
 * Represents a single statistics entry in the XML report.
 * <p>
 * This class encapsulates a specific data value (e.g., a specific genre or author name)
 * and the number of times it occurred in the dataset.
 */
public class StatsItem {
    @JacksonXmlProperty(localName = "value")
    private String value;

    @JacksonXmlProperty(localName = "count")
    private int count;

    /**
     * Default constructor required for Jackson deserialization.
     */
    public StatsItem() {}

    /**
     * Constructs a new StatsItem.
     *
     * @param value the statistical value
     * @param count the frequency of this value
     */
    public StatsItem(String value, int count) {
        this.value = value;
        this.count = count;
    }
}