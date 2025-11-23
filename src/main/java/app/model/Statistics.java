package app.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/**
 * Root container for the XML statistics report.
 * <p>
 * This class wraps a list of {@link StatsItem} objects to form the structure
 * required for the output XML file.
 */
@JacksonXmlRootElement(localName = "statistics")
public class Statistics {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "item")
    private List<StatsItem> items;

    /**
     * Default constructor required for Jackson deserialization.
     */
    public Statistics() {}

    /**
     * Constructs a new Statistics object wrapping the provided items.
     *
     * @param items the list of statistical items to include in the report
     */
    public Statistics(List<StatsItem> items) {
        this.items = items;
    }
}