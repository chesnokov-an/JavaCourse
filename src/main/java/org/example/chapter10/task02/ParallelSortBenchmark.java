package org.example.chapter10.task02;

import java.util.Arrays;
import java.util.Random;

public class ParallelSortBenchmark {
    private static long time(int[] data, boolean parallel) {
        int[] copy = data.clone();
        long start = System.nanoTime();
        if (parallel) {
            Arrays.parallelSort(copy);
        } else {
            Arrays.sort(copy);
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    static void main() {
        Random random = new Random(42);
        System.out.println(" Размер |  sort | parallelSort");
        for (int size : new int[]{10_000, 100_000, 1_000_000, 5_000_000}) {
            int[] data = random.ints(size).toArray();
            System.out.printf("%7d | %5d | %12d%n", size, time(data, false), time(data, true));
        }
        System.out.println("Порог зависит от числа ядер и загрузки компьютера.");
    }
}
