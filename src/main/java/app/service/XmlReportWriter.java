package app.service;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import app.model.Statistics;
import app.model.StatsItem;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Service class responsible for generating XML reports from statistical data.
 * Uses Jackson XmlMapper for object serialization.
 */
public class XmlReportWriter {
    /**
     * Jackson XML mapper instance.
     * Used for serializing the final statistics map into the output XML report.
     */
    private static final XmlMapper xmlMapper = new XmlMapper();

    /**
     * Writes the provided statistics map to an XML file.
     *
     * @param statistics map containing the data (e.g., genre -> count)
     * @param reportName the base name for the report file (without extension)
     * @return the generated File object, or null if an error occurred
     */
    public static File writeStatisticsToXml(Map<String, Integer> statistics, String reportName) {
        File reportFile = new File(reportName + ".xml");
        try {
            xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);
            xmlMapper.writeValue(reportFile, statisticsToXML(statistics));
            return reportFile;
        } catch (IOException e) {
            System.err.printf("Error writing statistics to XML '%s': %s", reportFile.getAbsolutePath(), e);
        }
        return null;
    }

    /**
     * Converts the raw map of statistics into the XML-compatible wrapper object.
     * Also sorts the data by count in descending order.
     *
     * @param statistics map of key-value pairs (value -> count)
     * @return a Statistics object ready for XML serialization
     */
    private static Statistics statisticsToXML(Map<String, Integer> statistics) {
        List<Map.Entry<String, Integer>> sortedStatistics = statistics
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .toList();

        List<StatsItem> statItems = sortedStatistics
                .stream()
                .map(e -> new StatsItem(e.getKey(), e.getValue()))
                .toList();

        return new Statistics(statItems);
    }
}