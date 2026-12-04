package org.example.chapter10.task03;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public class WordSearchTasks {
    private static Callable<Path> search(Path file, String target) {
        return () -> {
            try (Stream<String> lines = Files.lines(file)) {
                if (lines.peek(line -> pause(file))
                        .anyMatch(line -> line.toLowerCase(Locale.ROOT).contains(target))) {
                    return file;
                }
            }
            throw new NoSuchElementException(file.getFileName().toString());
        };
    }

    private static void pause(Path file) {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            System.out.println("Прервана: " + file.getFileName());
            Thread.currentThread().interrupt();
            throw new CancellationException("прерывание");
        }
    }

    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        List<Callable<Path>> tasks = files.stream().map(file -> search(file, "secret")).toList();
        ExecutorService pool = Executors.newFixedThreadPool(files.size());

        try {
            Path found = pool.invokeAny(tasks);
            System.out.println("Найден: " + found.getFileName());
        } catch (ExecutionException e) {
            System.out.println("Слово не найдено.");
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }
    }
}
