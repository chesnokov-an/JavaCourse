package org.example.chapter10.task10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.stream.Stream;

public class BlockingQueueSearch {
    private static final Path DIR = Path.of("src/main/java/org/example/chapter10/data");
    private static final Path END = Path.of("__END__");

    static void main() throws Exception {
        BlockingQueue<Path> queue = new LinkedBlockingQueue<>();
        Thread producer = new Thread(() -> {
            try (Stream<Path> paths = Files.walk(DIR)) {
                paths.filter(Files::isRegularFile).forEach(queue::add);
            } catch (IOException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            queue.add(END);
        });

        List<Thread> consumers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Thread consumer = new Thread(() -> consume(queue), "consumer-" + i);
            consumers.add(consumer);
            consumer.start();
        }

        producer.start();
        producer.join();
        for (Thread consumer : consumers) {
            consumer.join();
        }
        System.out.println("Поиск завершён.");
    }

    private static void consume(BlockingQueue<Path> queue) {
        try {
            while (true) {
                Path file = queue.take();
                if (file.equals(END)) {
                    queue.add(END);
                    return;
                }
                try (Stream<String> lines = Files.lines(file)) {
                    lines.filter(line -> line.toLowerCase(Locale.ROOT).contains("secret"))
                            .forEach(line -> System.out.println(file.getFileName() + ": " + line));
                } catch (IOException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
