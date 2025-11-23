# Anime Statistics CLI

A command-line tool for analyzing datasets of anime information. The application parses JSON files, aggregates
statistics based on selected criteria (e.g., genres, author, year), and generates an XML report.

It utilizes multi-threading and stream processing (Jackson Streaming API) to handle large files efficiently without
consuming excessive memory.

## Build

To build the project and create an executable JAR file:

```bash
mvn clean package
```

The executable JAR will be located in the target/ directory.

## Usage

Run the application by providing the folder path, criteria, and optional thread count.
Syntax:

```bash
java -jar target/anime-statistics-cli-1.0-SNAPSHOT.jar <folder_path> <criteria> [thread_count]
```

- folder_path: Path to the directory containing .json files.
- criteria: The attribute to analyze. Options: author, genres, year.
- thread_count (Optional): Number of threads to use (default: 4).

**Examples:**

Analyze genres using 8 threads:

```bash
java -jar target/anime-statistics-cli-1.0-SNAPSHOT.jar ./data/real genres 8
```

Analyze years using 1 thread:

```bash
java -jar target/anime-statistics-cli-1.0-SNAPSHOT.jar ./data/real year 1
```

Analyze authors using default (4) threads:

```bash
java -jar target/anime-statistics-cli-1.0-SNAPSHOT.jar ./data/real author
```

## Main entities
#### Core Services & Logic
- JsonProcessor: Handles the discovery and parsing of data files.
- StatsCollector: Responsible for aggregating the statistics.
- XmlReportWriter: Manages the output generation: converts the raw statistics map into the Statistics model, prepares data and serializes it into an XML.
#### Data Models:
- Anime: Represents a single anime entry deserialized from the input JSON files.
- StatsItem: Represents a single statistical data point in the final report.
- Statistics: The root container for the XML report.

## I/O Examples

### Example Input:

```json
[
  {
    "title": "Tomorrow's Joe 2",
    "author": "Tokyo Movie Shinsha",
    "genres": "Drama, Sports",
    "score": 8.73,
    "year": 1980
  },
  {
    "title": "Mushi-shi: Next Passage Part 2",
    "author": "Artland",
    "genres": "Adventure, Mystery, Slice of Life, Supernatural",
    "score": 8.73,
    "year": 2014
  }
]
```

### Example Output:

```xml
<statistics>
    <item>
        <value>comedy</value>
        <count>1654</count>
    </item>
    <item>
        <value>action</value>
        <count>1590</count>
    </item>
    <item>
        <value>fantasy</value>
        <count>1258</count>
    </item>
</statistics>
```

## Performance Analysis

The benchmark results collected on a dataset of large JSON files:
| Threads | Execution Time (ms) | Speedup vs Single Thread |
|---------|---------------------|--------------------------|
| 1 | 3182 | 1.0x (Base)              |
| 2 | 2629 | 1.21x |
| 4 | 1841 | 1.73x |
| 8 | 1142 | 2.79x |

On the test machine, 8 threads provided the best performance (reduced execution time by ~64%: from 3.1s to 1.1s), balancing CPU processing (JSON parsing) with I/O operations.

## Running Tests

Run all tests:

```bash
mvn test
```

Run a specific test class:

```bash
mvn test -Dtest=StatsCollectorTest
```
