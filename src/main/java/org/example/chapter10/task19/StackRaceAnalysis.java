package org.example.chapter10.task19;

public class StackRaceAnalysis {
    static void main() throws Exception {
        Stack stack = new Stack();
        Runnable push = () -> {
            for (int i = 0; i < 100_000; i++) {
                stack.push(i);
            }
        };
        Thread first = new Thread(push);
        Thread second = new Thread(push);
        first.start();
        second.start();
        first.join();
        second.join();

        System.out.println("После push: " + stack.size() + " (ожидалось 200000)");
        System.out.println("1) Два push читают один top и оба пишут top = n: один узел теряется.");
        System.out.println("2) push и pop переплетаются: pop может вернуть узел до записи value");
        System.out.println("   или перезаписать top старым next и потерять новый узел.");
    }
}
