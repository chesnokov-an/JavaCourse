package org.example.chapter10.task09;

import java.util.concurrent.atomic.LongAccumulator;
import java.util.stream.LongStream;

public class LongAccumulatorDemo {
    static void main() {
        LongAccumulator max = new LongAccumulator(Long::max, Long.MIN_VALUE);
        LongAccumulator min = new LongAccumulator(Long::min, Long.MAX_VALUE);

        LongStream.of(5, -3, 18, 0, -20, 7, 42, 11).parallel().forEach(value -> {
            max.accumulate(value);
            min.accumulate(value);
        });

        System.out.println("Максимум: " + max.get());
        System.out.println("Минимум:  " + min.get());
    }
}
