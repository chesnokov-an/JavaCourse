package org.example.chapter10.task05;

import org.example.chapter10.util.TextFiles;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class WordIndexMerge {
    public static ConcurrentHashMap<String, Set<File>> index(List<Path> files) {
        var index = new ConcurrentHashMap<String, Set<File>>();
        files.parallelStream().forEach(path -> {
            File file = path.toFile();
            try (Stream<String> words = TextFiles.words(path)) {
                words.map(word -> word.toLowerCase(Locale.ROOT)).forEach(word ->
                        index.merge(word, Set.of(file), (old, added) -> {
                            Set<File> merged = new HashSet<>(old);
                            merged.addAll(added);
                            return merged;
                        }));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        return index;
    }

    static void main() throws Exception {
        var index = index(TextFiles.files(Path.of("src/main/java/org/example/chapter10/data")));
        for (String word : List.of("java", "stream", "file", "merge")) {
            System.out.println(word + ": " + index.getOrDefault(word, Set.of()).stream()
                    .map(File::getName).sorted().toList());
        }
        System.out.println("merge() атомарно обновляет множество файлов для слова.");
    }
}
