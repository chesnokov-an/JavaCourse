package org.example.chapter10.task21;

import org.example.chapter10.task20.Queue;

public class QueueRaceAnalysis {
    static void main() throws Exception {
        int size = getSize();

        System.out.println("После add: " + size + " (ожидалось 200000)");
        System.out.println("1) Два add видят head == null и оба пишут head: один узел теряется.");
        System.out.println("2) add пишет tail = n до tail.value; remove может прочитать null,");
        System.out.println("   а одновременные add/remove теряют или дублируют элементы.");
    }

    private static int getSize() throws InterruptedException {
        Queue queue = new Queue();
        Thread first = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                queue.add("a" + i);
            }
        });
        Thread second = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                queue.add("b" + i);
            }
        });
        first.start();
        second.start();
        first.join();
        second.join();

        int size = 0;
        while (queue.remove() != null) {
            size++;
        }
        return size;
    }
}
