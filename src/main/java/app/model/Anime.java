package app.model;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.util.Arrays;
import java.util.List;

/**
 * Data model representing an anime entry.
 * Contains information about title, author, genres, score, and year.
 * Genres are stored as a CSV string in JSON and converted to a list.
 */
public class Anime {
    private String title;
    private String author;
    private List<String> genres;
    private double score;
    private int year;

    /**
     * Gets the anime title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the anime author/creator.
     *
     * @return the author name
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Sets genres from a CSV string.
     * Splits the input by commas and trims whitespace from each genre.
     * This method is used during JSON deserialization.
     *
     * @param genresCsv comma-separated string of genres
     */
    @SuppressWarnings("unused")
    @JsonSetter("genres")
    public void setGenresCsv(String genresCsv) {
        if (genresCsv == null || genresCsv.isEmpty()) {
            this.genres = List.of();
        } else {
            this.genres = Arrays.stream(genresCsv.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
    }

    /**
     * Gets the list of genres.
     *
     * @return list of genre strings
     */
    public List<String> getGenres() {
        return genres;
    }

    /**
     * Gets the anime score/rating.
     *
     * @return the score as a double
     */
    public double getScore(){
        return score;
    }

    /**
     * Gets the release year.
     *
     * @return the year as an integer
     */
    public int getYear() {
        return year;
    }
}