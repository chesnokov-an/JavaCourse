package org.example.chapter08.extra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAnalyzer {
    record Entry(String endpoint, Instant time, long durationMs, int status) {}

    record Stats(long total, long errors) {
        double percent() {
            return total == 0 ? 0 : 100.0 * errors / total;
        }
    }

    private static Stream<String> lines(Path file) {
        try {
            return Files.lines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void main() throws Exception {
        Path dir = Path.of("src/main/java/org/example/chapter08/extra/logs");
        int k = 3;

        // Files.lines() читает построчно, flatMap() закрывает каждый файл после чтения
        try (Stream<Entry> entries = Files.list(dir)
                .filter(path -> path.toString().endsWith(".log"))
                .flatMap(LogAnalyzer::lines)
                .filter(line -> !line.isBlank())
                .map(line -> line.split(" "))
                .map(p -> new Entry(p[0], Instant.parse(p[1]),
                        Long.parseLong(p[2]), Integer.parseInt(p[3])))) {

            Map<String, Stats> stats = entries.collect(Collectors.groupingBy(
                    Entry::endpoint,
                    Collectors.teeing(
                            Collectors.counting(),
                            Collectors.filtering(e -> e.status() != 200, Collectors.counting()),
                            Stats::new)));

            long total = stats.values().stream().mapToLong(Stats::total).sum();
            System.out.println("Запросов: " + total + ", эндпоинтов: " + stats.size());
            System.out.println("\n" + k + " худших эндпоинта:");

            stats.entrySet().stream()
                    .sorted(Comparator.comparingDouble((Map.Entry<String, Stats> e) ->
                                    e.getValue().percent()).reversed())
                    .limit(k)
                    .forEach(e -> System.out.printf("%-16s %5.1f%% (%d из %d)%n",
                            e.getKey(), e.getValue().percent(),
                            e.getValue().errors(), e.getValue().total()));
        }
    }
}
