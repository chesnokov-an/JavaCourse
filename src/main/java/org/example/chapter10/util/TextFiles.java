package org.example.chapter10.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class TextFiles {
    private TextFiles() {
    }

    public static Stream<String> words(Path file) throws IOException {
        return Files.lines(file)
                .flatMap(line -> Arrays.stream(line.split(" ")))
                .filter(word -> !word.isBlank());
    }

    public static List<Path> files(Path directory) throws IOException {
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.filter(Files::isRegularFile).toList();
        }
    }

    public static long wordCount(Path file) {
        try (Stream<String> words = words(file)) {
            return words.count();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Map<String, Integer> counts(Path file) {
        Map<String, Integer> counts = new HashMap<>();
        try (Stream<String> words = words(file)) {
            words.map(word -> word.toLowerCase(Locale.ROOT))
                    .forEach(word -> counts.merge(word, 1, Integer::sum));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return counts;
    }

    public static void printTop(Map<String, ? extends Number> counts) {
        System.out.println("10 самых частых слов:");
        counts.entrySet().stream()
                .sorted((left, right) -> {
                    int result = Double.compare(
                            right.getValue().doubleValue(), left.getValue().doubleValue());
                    return result != 0 ? result : left.getKey().compareTo(right.getKey());
                })
                .limit(10)
                .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue()));
    }
}
