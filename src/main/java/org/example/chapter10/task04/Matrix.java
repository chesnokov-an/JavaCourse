package org.example.chapter10.task04;

public record Matrix(long a, long b, long c, long d) {
    public static final Matrix IDENTITY = new Matrix(1, 0, 0, 1);
    public static final Matrix F = new Matrix(1, 1, 1, 0);

    public Matrix multiply(Matrix other) {
        return new Matrix(
                a * other.a + b * other.c,
                a * other.b + b * other.d,
                c * other.a + d * other.c,
                c * other.b + d * other.d);
    }
}
