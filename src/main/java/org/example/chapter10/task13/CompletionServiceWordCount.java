package org.example.chapter10.task13;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompletionServiceWordCount {
    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        ExecutorService pool = Executors.newFixedThreadPool(4);
        CompletionService<Map<String, Integer>> service = new ExecutorCompletionService<>(pool);
        files.forEach(file -> service.submit(() -> TextFiles.counts(file)));

        Map<String, Integer> total = new HashMap<>();
        for (int i = 0; i < files.size(); i++) {
            service.take().get().forEach((word, count) -> total.merge(word, count, Integer::sum));
            System.out.println("Получен результат " + (i + 1));
        }
        pool.shutdown();

        TextFiles.printTop(total);
        System.out.println("CompletionService выдаёт результаты по мере готовности.");
    }
}
