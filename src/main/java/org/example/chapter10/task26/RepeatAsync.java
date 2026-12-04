package org.example.chapter10.task26;

import java.net.PasswordAuthentication;
import java.util.Arrays;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class RepeatAsync {
    public static <T> CompletableFuture<T> repeat(Supplier<T> action, Predicate<T> until) {
        return CompletableFuture.supplyAsync(action)
                .thenComposeAsync(value -> until.test(value)
                        ? CompletableFuture.completedFuture(value)
                        : repeat(action, until));
    }

    static void main() {
        Scanner scanner = new Scanner(System.in);
        Supplier<PasswordAuthentication> read = () -> {
            System.out.print("Логин: ");
            String login = scanner.nextLine();
            System.out.print("Пароль: ");
            return new PasswordAuthentication(login, scanner.nextLine().toCharArray());
        };
        Predicate<PasswordAuthentication> check = auth -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
            return Arrays.equals(auth.getPassword(), "secret".toCharArray());
        };

        System.out.println("Принят: " + repeat(read, check).join().getUserName());
    }
}
