package org.example.chapter10.task01;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class ParallelFileSearch {
    private static boolean contains(Path file, String target) {
        try (Stream<String> lines = Files.lines(file)) {
            return lines.anyMatch(line -> line.toLowerCase(Locale.ROOT).contains(target));
        } catch (IOException e) {
            return false;
        }
    }

    static void main() throws Exception {
        Path dir = Path.of("src/main/java/org/example/chapter10/data");
        String target = "stream";

        try (Stream<Path> paths = Files.walk(dir)) {
            List<Path> files = paths.filter(Files::isRegularFile).parallel()
                    .filter(path -> contains(path, target)).toList();
            System.out.println("Файлы: " + files.stream().map(p -> p.getFileName().toString()).toList());
        }

        try (Stream<Path> paths = Files.walk(dir)) {
            Path first = paths.filter(Files::isRegularFile).parallel()
                    .filter(path -> contains(path, target)).findFirst().orElse(null);
            System.out.println("Первый: " + (first == null ? "нет" : first.getFileName()));
        }

        System.out.println("Обход каталога последовательный, проверка файлов — параллельная.");
    }
}
