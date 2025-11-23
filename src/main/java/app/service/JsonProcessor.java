package app.service;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * JSON parser that uses streaming API to process large files efficiently.
 * Provides methods for parsing JSON arrays and discovering JSON files recursively.
 */
public class JsonProcessor {
    /**
     * Factory for creating JsonParser instances for streaming.
     */
    private final JsonFactory jsonFactory;

    /**
     * ObjectMapper used for binding JSON tokens to Java objects.
     */
    private final ObjectMapper mapper;

    /**
     * Creates a new Parser with default Jackson configuration.
     */
    public JsonProcessor() {
        this.jsonFactory = new JsonFactory();
        this.mapper = new ObjectMapper();
    }

    /**
     * Recursively lists all JSON files in a directory and its subdirectories.
     *
     * @param folder the root folder to search
     * @return list of all JSON files found
     */
    public static List<File> listJsonFiles(File folder) {
        List<File> files = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(folder.toPath())) {
            files = paths.filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .filter(f -> f.getName().endsWith(".json"))
                    .toList();
        } catch (IOException e) {
            System.err.printf("Error parsing files from folder '%s': %s\n",
                              folder.getAbsolutePath(), e);
        }
        return files;
    }

    /**
     * Parses a JSON array file using streaming API.
     * Does not load the entire file into memory, processes elements one by one.
     *
     * @param <T> the type to deserialize JSON elements into
     * @param file the JSON file to parse
     * @param clazz the class of the type T
     * @param consumer consumer that processes each parsed element
     * @throws IOException if file reading or parsing fails
     * @throws IllegalStateException if the JSON file doesn't start with an array
     */
    public <T> void parseJsonArray(File file, Class<T> clazz, Consumer<T> consumer) throws IOException {
        try (JsonParser parser = jsonFactory.createParser(file)) {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("Expected [ at start of JSON array");
            }
            while (parser.nextToken() == JsonToken.START_OBJECT) {
                T value = mapper.readValue(parser, clazz);
                consumer.accept(value);
            }
        }
    }
}