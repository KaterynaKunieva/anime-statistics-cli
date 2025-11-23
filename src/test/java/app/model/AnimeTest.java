package app.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Anime} model class.
 * Tests JSON deserialization, genre parsing, and getter methods.
 */
class AnimeTest {
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Tests that all fields are correctly deserialized from JSON.
     */
    @Test
    void testJsonDeserialization() throws Exception {
        String json = """
                {
                    "title": "Attack on Titan",
                    "author": "Hajime Isayama",
                    "genres": "Action, Drama, Fantasy",
                    "score": 9.0,
                    "year": 2013
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertAll("anime properties",
                  () -> assertEquals("Attack on Titan", anime.getTitle()),
                  () -> assertEquals("Hajime Isayama", anime.getAuthor()),
                  () -> assertEquals(List.of("Action", "Drama", "Fantasy"), anime.getGenres()),
                  () -> assertEquals(9.0, anime.getScore()),
                  () -> assertEquals(2013, anime.getYear())
        );
    }

    /**
     * Tests genre parsing with various whitespace configurations.
     */
    @ParameterizedTest
    @CsvSource({
            "'Action,Drama,Fantasy', 'Action, Drama, Fantasy'",
            "'Action , Drama , Fantasy', 'Action, Drama, Fantasy'",
            "'Action,  Drama,  Fantasy', 'Action, Drama, Fantasy'",
            "'  Action  ,  Drama  ,  Fantasy  ', 'Action, Drama, Fantasy'"
    })
    void testGenresCsvParsingWithWhitespace(String input, String expected) throws Exception {
        String json = String.format("""
                                            {
                                                "title": "Test Anime",
                                                "genres": "%s"
                                            }
                                            """, input);

        Anime anime = mapper.readValue(json, Anime.class);
        String[] expectedGenres = expected.split(", ");

        assertThat(anime.getGenres())
                .hasSize(expectedGenres.length)
                .containsExactly(expectedGenres);
    }

    /**
     * Tests that null and empty genre strings result in empty lists.
     */
    @ParameterizedTest
    @NullAndEmptySource
    void testGenresCsvParsingWithNullOrEmpty(String genres) {
        Anime anime = new Anime();
        anime.setGenresCsv(genres);

        assertThat(anime.getGenres())
                .isNotNull()
                .isEmpty();
    }

    /**
     * Tests parsing of single genre without commas.
     */
    @Test
    void testSingleGenre() throws Exception {
        String json = """
                {
                    "title": "Test Anime",
                    "genres": "Action"
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertThat(anime.getGenres())
                .hasSize(1)
                .containsExactly("Action");
    }

    /**
     * Tests that genre list is immutable after deserialization.
     */
    @Test
    void testGenresListIsImmutable() throws Exception {
        String json = """
                {
                    "title": "Test Anime",
                    "genres": "Action, Drama"
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertThrows(UnsupportedOperationException.class,
                     () -> anime.getGenres().add("NewGenre"));
    }

    /**
     * Tests deserialization with missing optional fields.
     */
    @Test
    void testPartialDeserialization() throws Exception {
        String json = """
                {
                    "title": "Minimal Anime"
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertAll("partial deserialization",
                  () -> assertEquals("Minimal Anime", anime.getTitle()),
                  () -> assertNull(anime.getAuthor()),
                  () -> assertNull(anime.getGenres()),
                  () -> assertEquals(0.0, anime.getScore()),
                  () -> assertEquals(0, anime.getYear())
        );
    }

    /**
     * Tests score with decimal precision.
     */
    @Test
    void testScoreWithDecimalPrecision() throws Exception {
        String json = """
                {
                    "title": "Test",
                    "score": 8.75
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertEquals(8.75, anime.getScore(), 0.001);
    }

    /**
     * Tests parsing genres with special characters.
     */
    @Test
    void testGenresWithSpecialCharacters() throws Exception {
        String json = """
                {
                    "title": "Test",
                    "genres": "Sci-Fi, Slice-of-Life, Post-Apocalyptic"
                }
                """;

        Anime anime = mapper.readValue(json, Anime.class);

        assertThat(anime.getGenres())
                .containsExactly("Sci-Fi", "Slice-of-Life", "Post-Apocalyptic");
    }
}