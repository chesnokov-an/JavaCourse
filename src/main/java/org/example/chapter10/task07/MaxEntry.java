package org.example.chapter10.task07;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MaxEntry {
    public static Map.Entry<String, Long> maxEntry(ConcurrentHashMap<String, Long> map) {
        return map.reduceEntries(1, (left, right) ->
                left.getValue() >= right.getValue() ? left : right);
    }

    static void main() {
        var words = new ConcurrentHashMap<String, Long>();
        words.put("java", 12L);
        words.put("stream", 25L);
        words.put("file", 18L);
        words.put("thread", 7L);

        System.out.println("Максимум: " + maxEntry(words));
    }
}
