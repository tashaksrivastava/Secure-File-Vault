package com.securefilevault.service;

import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

public class LoginRateLimiterTest {

    private static void check(
            boolean condition,
            String label) {

        if (!condition) {
            throw new AssertionError(label);
        }

        System.out.println("PASS - " + label);
    }

    public static void main(String[] args) {

        // Simulated clock for testing
        AtomicLong time = new AtomicLong();

        LoginRateLimiter limiter =
                new LoginRateLimiter(time::get);

        // Test 1 - First five attempts are allowed
        check(
                IntStream.range(0, 5)
                        .allMatch(i ->
                                limiter.tryAcquire(
                                        "ip1",
                                        "demo1") == 0),
                "Five admitted");

        // Test 2 - Username limit applies across IP addresses
        check(
                limiter.tryAcquire(
                        "ip2",
                        " DEMO1 ") == 60,
                "Same account across IPs and case changes");

        // Test 3 - A different username remains available
        check(
                limiter.tryAcquire(
                        "ip1",
                        "demo2") == 0,
                "Separate username");

        // Test 4 - Remaining time rounds up correctly
        time.set(59_500_000_000L);

        check(
                limiter.tryAcquire(
                        "ip1",
                        "demo1") == 1,
                "Round up");

        // Test 5 - Automatic recovery
        time.set(60_000_000_000L);

        check(
                limiter.tryAcquire(
                        "ip1",
                        "demo1") == 0,
                "Automatic recovery");

        // Test 6 - IP allowance
        check(
                IntStream.range(0, 30)
                        .allMatch(i ->
                                limiter.tryAcquire(
                                        "ip3",
                                        "user" + i) == 0),
                "IP allowance");

        // Test 7 - IP limit reached
        check(
                limiter.tryAcquire(
                        "ip3",
                        "another") == 60,
                "IP limit");

        // Test 8 - Concurrent access
        long admitted = IntStream.range(0, 20)
                .parallel()
                .filter(i ->
                        limiter.tryAcquire(
                                "ip4",
                                "parallel") == 0)
                .count();

        check(
                admitted == 5,
                "Concurrent calls");

        // Test 9 - Individual attempts expire separately
        LoginRateLimiter roll =
                new LoginRateLimiter(time::get);

        roll.tryAcquire("a", "name");

        time.addAndGet(20_000_000_000L);

        for (int i = 0; i < 4; i++) {
            roll.tryAcquire("a", "name");
        }

        time.addAndGet(40_000_000_000L);

        check(
                roll.tryAcquire("a", "name") == 0
                && roll.tryAcquire("a", "name") == 20,
                "Individual expiration");

        // Test 10 - Memory capacity protection
        LoginRateLimiter full =
                new LoginRateLimiter(time::get);

        for (int i = 0; i < 10_000; i++) {

            full.tryAcquire(
                    "source" + i,
                    "name" + i);
        }

        check(
                full.tryAcquire("new", "new") == 60,
                "Capacity limit");

        // Test 11 - Recovery after capacity expiration
        time.addAndGet(60_000_000_000L);

        check(
                full.tryAcquire("new", "new") == 0,
                "Capacity recovery");

        System.out.println();
        System.out.println(
                "All 11 rate limiting tests passed.");
    }
}