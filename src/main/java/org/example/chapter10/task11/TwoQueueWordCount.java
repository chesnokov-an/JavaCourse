package org.example.chapter10.task11;

import org.example.chapter10.util.TextFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Stream;

public class TwoQueueWordCount {
    private static final Path DIR = Path.of("src/main/java/org/example/chapter10/data");
    private static final Path END = Path.of("__END__");

    static void main() throws Exception {
        BlockingQueue<Path> fileQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Map<String, Integer>> results = new LinkedBlockingQueue<>();

        Thread producer = new Thread(() -> {
            try (Stream<Path> paths = Files.walk(DIR)) {
                paths.filter(Files::isRegularFile).forEach(fileQueue::add);
            } catch (IOException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            fileQueue.add(END);
        });
        List<Thread> consumers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Thread consumer = new Thread(() -> consume(fileQueue, results), "consumer-" + i);
            consumers.add(consumer);
            consumer.start();
        }

        producer.start();
        producer.join();
        for (Thread consumer : consumers) {
            consumer.join();
        }

        Map<String, Integer> total = new HashMap<>();
        while (!results.isEmpty()) {
            results.take().forEach((word, count) -> total.merge(word, count, Integer::sum));
        }
        TextFiles.printTop(total);
        System.out.println("Каждый потребитель строил локальный словарь; ConcurrentHashMap не нужен.");
    }

    private static void consume(BlockingQueue<Path> files, BlockingQueue<Map<String, Integer>> results) {
        try {
            while (true) {
                Path file = files.take();
                if (file.equals(END)) {
                    files.add(END);
                    return;
                }
                results.add(TextFiles.counts(file));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
