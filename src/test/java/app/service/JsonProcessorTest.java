package app.service;

import app.model.Anime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonProcessorTest {
    @Test
    @DisplayName("Should recursively find only .json files")
    void listJsonFiles_ShouldFilterAndRecurse(@TempDir Path tempDir) throws IOException {
        // Arrange: Create a directory structure
        Files.createFile(tempDir.resolve("data.json"));
        Files.createFile(tempDir.resolve("image.png"));

        Path subDir = tempDir.resolve("subdir");
        Files.createDirectory(subDir);
        Files.createFile(subDir.resolve("nested.json"));

        // Act
        List<File> result = JsonProcessor.listJsonFiles(tempDir.toFile());

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(File::getName)
                .containsExactlyInAnyOrder("data.json", "nested.json");
    }

    @Test
    @DisplayName("Should parse a valid JSON array into Anime objects")
    void parseJsonArray_ShouldParseValidJson(@TempDir Path tempDir) throws IOException {
        // Arrange: Create a valid JSON file
        File jsonFile = tempDir.resolve("valid.json").toFile();
        String jsonContent = """
                [
                  {
                    "title": "Naruto",
                    "genres": "Action, Adventure",
                    "year": 2002
                  },
                  {
                    "title": "Bleach",
                    "genres": "Action",
                    "year": 2004
                  }
                ]
                """;
        Files.writeString(jsonFile.toPath(), jsonContent);

        JsonProcessor processor = new JsonProcessor();
        List<Anime> results = new ArrayList<>();

        // Act
        processor.parseJsonArray(jsonFile, Anime.class, results::add);

        // Assert
        assertThat(results).hasSize(2);

        Anime first = results.get(0);
        assertThat(first.getTitle()).isEqualTo("Naruto");
        assertThat(first.getYear()).isEqualTo(2002);
        assertThat(first.getGenres()).containsExactly("Action", "Adventure");
    }

    @Test
    @DisplayName("Should throw exception if JSON does not start with an array")
    void parseJsonArray_ShouldThrowOnInvalidStructure(@TempDir Path tempDir) throws IOException {
        // Arrange: Create a JSON file that is an Object {}, not an Array []
        File jsonFile = tempDir.resolve("invalid.json").toFile();
        String jsonContent = """
                {
                    "error": "This is not an array"
                }
                """;
        Files.writeString(jsonFile.toPath(), jsonContent);

        JsonProcessor processor = new JsonProcessor();

        // Act & Assert
        // We expect IllegalStateException because parser.nextToken() won't be START_ARRAY
        assertThrows(IllegalStateException.class, () ->
                processor.parseJsonArray(jsonFile, Anime.class, anime -> {
                })
        );
    }
}