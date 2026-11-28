package org.example.chapter08.peek_problem;

import java.util.stream.Stream;

public class PeekProblem {
    static void main() {
        long res = Stream.of("fsfrf", "ereere", "erererererer")
                        .peek(System.out::println)
                        .count();

//        long res = Stream.generate(() -> "r")
//                        .peek(System.out::println)
//                        .count();

    System.out.println(res);
    }
}
