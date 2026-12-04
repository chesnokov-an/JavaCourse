package org.example.chapter10.task23;

public class ReentrantLockError {

    static void main() {
        System.out.println("Ошибка: synchronized (new ReentrantLock()) создаёт новый монитор.");
        System.out.println("Потоки не исключают друг друга; нужен lock()/unlock().");
    }
}
