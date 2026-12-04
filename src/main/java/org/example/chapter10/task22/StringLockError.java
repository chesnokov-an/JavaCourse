package org.example.chapter10.task22;

public class StringLockError {
    static void main() {
        String first = "LOCK";
        String second = "LOCK";
        System.out.println("first == second: " + (first == second));
        System.out.println("Ошибка: строковый литерал интернируется и служит общим монитором.");
        System.out.println("Посторонний код с synchronized (\"LOCK\") блокирует этот стек.");
        System.out.println("Поле myLock не final — монитор можно подменить.");
        System.out.println("Исправление: private final Object lock = new Object();");
    }
}
