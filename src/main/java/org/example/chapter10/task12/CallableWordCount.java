package org.example.chapter10.task12;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CallableWordCount {
    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Callable<Map<String, Integer>>> tasks = new ArrayList<>();
        for (Path file : files) {
            tasks.add(() -> TextFiles.counts(file));
        }

        List<Future<Map<String, Integer>>> futures = pool.invokeAll(tasks);
        pool.shutdown();

        Map<String, Integer> total = new HashMap<>();
        for (Future<Map<String, Integer>> future : futures) {
            future.get().forEach((word, count) -> total.merge(word, count, Integer::sum));
        }
        TextFiles.printTop(total);
        System.out.println("Каждый Callable строит свой HashMap; общая карта не нужна.");
    }
}
