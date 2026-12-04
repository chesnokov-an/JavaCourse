package org.example.chapter10.task14;

import org.example.chapter10.util.TextFiles;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentWordFrequency {
    static void main() throws Exception {
        List<Path> files = TextFiles.files(Path.of("src/main/java/org/example/chapter10/data"));
        var frequencies = new ConcurrentHashMap<String, Long>();

        files.parallelStream().forEach(file ->
                TextFiles.counts(file).forEach((word, count) ->
                        frequencies.merge(word, count.longValue(), Long::sum)));

        TextFiles.printTop(frequencies);
        System.out.println("merge() атомарен для каждого ключа.");
    }
}
