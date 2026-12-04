package org.example.chapter10.task18;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.LongAdder;

public class LongAdderWordCount {
    private static final LongAdder count = new LongAdder();

    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        long expected = files.stream().mapToLong(TextFiles::wordCount).sum();

        for (int run = 1; run <= 10; run++) {
            count.reset();
            CountDownLatch start = new CountDownLatch(1);
            List<Thread> threads = getThreads(files, start);

            start.countDown();
            for (Thread thread : threads) {
                thread.join();
            }
            System.out.printf("Запуск %2d: ожидалось %d, получено %d%n", run, expected, count.sum());
        }
        System.out.println("LongAdder складывает обновления в несколько ячеек.");
    }

    private static List<Thread> getThreads(List<Path> files, CountDownLatch start) {
        List<Thread> threads = new ArrayList<>();

        for (Path file : files) {
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                count.add(TextFiles.wordCount(file));
            });
            threads.add(thread);
            thread.start();
        }
        return threads;
    }
}
