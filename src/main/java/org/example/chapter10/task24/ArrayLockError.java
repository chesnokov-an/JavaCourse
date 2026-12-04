package org.example.chapter10.task24;

public class ArrayLockError {

    static void main() {
        System.out.println("Ошибка: synchronized (values), затем values = Arrays.copyOf(...).");
        System.out.println("Монитор заменяется, потоки входят в разные synchronized.");
    }
}
