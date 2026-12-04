package org.example.chapter10.task17;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class LockedWordCount {
    private static final Object LOCK = new Object();
    private static long count = 0;

    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        long expected = files.stream().mapToLong(TextFiles::wordCount).sum();

        for (int run = 1; run <= 10; run++) {
            count = 0;
            CountDownLatch start = new CountDownLatch(1);
            List<Thread> threads = getThreads(files, start);

            start.countDown();
            for (Thread thread : threads) {
                thread.join();
            }
            System.out.printf("Запуск %2d: ожидалось %d, получено %d%n", run, expected, count);
        }
        System.out.println("Блокировка делает обновление count атомарным.");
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
                long words = TextFiles.wordCount(file);
                synchronized (LOCK) {
                    count += words;
                }
            });
            threads.add(thread);
            thread.start();
        }
        return threads;
    }
}
