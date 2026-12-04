package org.example.chapter10.task04;

import java.util.Arrays;

public class FibonacciParallel {
    static void main() {
        int n = 50;
        Matrix[] matrices = new Matrix[n];
        Arrays.parallelSetAll(matrices, i -> i == 0 ? Matrix.IDENTITY : Matrix.F);
        Arrays.parallelPrefix(matrices, Matrix::multiply);

        for (int i = 0; i < 10; i++) {
            System.out.print(matrices[i].a() + " ");
        }
        System.out.println("\nF(50) = " + matrices[49].a());
    }
}
