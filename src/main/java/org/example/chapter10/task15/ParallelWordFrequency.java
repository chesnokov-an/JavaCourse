package org.example.chapter10.task15;

import org.example.chapter10.util.TextFiles;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ParallelWordFrequency {
    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        Map<String, Long> frequencies = files.parallelStream()
                .flatMap(ParallelWordFrequency::words)
                .map(word -> word.toLowerCase(Locale.ROOT))
                .collect(Collectors.groupingByConcurrent(word -> word, Collectors.counting()));

        TextFiles.printTop(frequencies);
        System.out.println("Потоковые операции не меняют внешнее состояние.");
    }

    private static Stream<String> words(Path file) {
        try {
            return TextFiles.words(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
