package org.example.chapter10.task08;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class CounterBenchmark {
    record Result(long millis, long value) {
    }

    private static Result measure(boolean atomic) throws Exception {
        int threads = 1000;
        int increments = 100_000;
        AtomicLong atomicCounter = new AtomicLong();
        LongAdder adder = new LongAdder();
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            Runnable task = () -> {
                try {
                    start.await();
                    for (int j = 0; j < increments; j++) {
                        if (atomic) {
                            atomicCounter.incrementAndGet();
                        } else {
                            adder.increment();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            };
            new Thread(null, task, "worker-" + i, 256 * 1024).start();
        }

        long begin = System.nanoTime();
        start.countDown();
        done.await();
        long value = atomic ? atomicCounter.get() : adder.sum();
        return new Result((System.nanoTime() - begin) / 1_000_000, value);
    }

    static void main() throws Exception {
        System.out.println("AtomicLong: " + measure(true));
        System.out.println("LongAdder:  " + measure(false));
        System.out.println("LongAdder обычно быстрее при высоком состязании.");
    }
}
