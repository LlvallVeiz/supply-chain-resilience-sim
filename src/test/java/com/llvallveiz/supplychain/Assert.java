package com.llvallveiz.supplychain;
/** Tiny assertion helper for the plain-main test harness (no JUnit needed). */
public final class Assert {
    public static int checks = 0;
    private Assert() {}
    public static void isTrue(boolean cond, String label) {
        checks++;
        if (!cond) throw new AssertionError("FAILED: " + label);
    }
    public static void close(double expected, double actual, double tolerance, String label) {
        checks++;
        if (Math.abs(expected - actual) > tolerance)
            throw new AssertionError("FAILED: " + label + " expected=" + expected + " actual=" + actual);
    }
    public static void equal(Object expected, Object actual, String label) {
        checks++;
        if (!expected.equals(actual))
            throw new AssertionError("FAILED: " + label + " expected=" + expected + " actual=" + actual);
    }
}
