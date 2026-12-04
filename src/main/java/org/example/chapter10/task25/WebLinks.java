package org.example.chapter10.task25;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class WebLinks {
    private static final Pattern LINK =
            Pattern.compile("href\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    private static String read(String url) {
        try (var input = URI.create(url).toURL().openStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось прочитать " + url, e);
        }
    }

    private static List<String> links(String html) {
        return LINK.matcher(html).results().map(match -> match.group(1)).toList();
    }

    static void main() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("URL: ");
        String input = scanner.hasNextLine() ? scanner.nextLine().strip() : "";
        String url = input.isEmpty() ? "https://example.com" : input;

        CompletableFuture.supplyAsync(() -> read(url))
                .thenApply(WebLinks::links)
                .thenAccept(list -> {
                    System.out.println("Ссылки:");
                    if (list.isEmpty()) {
                        System.out.println("  (нет)");
                    } else {
                        list.forEach(link -> System.out.println("  " + link));
                    }
                })
                .exceptionally(error -> {
                    System.out.println("Ошибка: " + error.getCause());
                    return null;
                });

        ForkJoinPool.commonPool().awaitQuiescence(10, TimeUnit.SECONDS);
    }
}
