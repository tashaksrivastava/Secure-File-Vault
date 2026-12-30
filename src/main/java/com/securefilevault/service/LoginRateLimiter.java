package com.securefilevault.service;

import java.util.*;
import java.util.function.LongSupplier;
import java.util.regex.Pattern;

public final class LoginRateLimiter {

    // One second expressed in nanoseconds
    private static final long SECOND = 1_000_000_000L;

    // Sliding observation window
    private static final long WINDOW = 60 * SECOND;

    // Maximum requests per username
    private static final int USER_LIMIT = 5;

    // Maximum requests per IP address
    private static final int IP_LIMIT = 30;

    // Bound the number of stored attempts
    private static final int MAX_PENDING = 10_000;

    // Match the username rules used by UserService
    private static final Pattern USERNAME =
            Pattern.compile("[a-zA-Z0-9_]{3,50}");

    // Store information about an admitted request
    private record Attempt(
            long time,
            String ip,
            String user) {
    }

    // Monotonic clock
    private final LongSupplier clock;

    // Store attempts in chronological order
    private final Deque<Attempt> pending =
            new ArrayDeque<>();

    // Store timestamps associated with each IP and username
    private final Map<String, Deque<Long>> times =
            new HashMap<>();

    // Production constructor
    public LoginRateLimiter() {
        this(System::nanoTime);
    }

    // Constructor used for deterministic testing
    LoginRateLimiter(LongSupplier clock) {
        this.clock = clock;
    }

    /*
     * Return 0 when the request is allowed.
     * Otherwise return the remaining wait in seconds.
     */
    public synchronized int tryAcquire(
            String address,
            String username) {

        long now = clock.getAsLong();

        // Remove expired attempts
        while (!pending.isEmpty()
                && now - pending.getFirst().time() >= WINDOW) {

            Attempt old = pending.removeFirst();

            expire(old.ip());

            if (old.user() != null) {
                expire(old.user());
            }
        }

        // Create an IP-specific key
        String ip = "ip:" + address;

        // Normalize the username
        String name = username == null
                ? ""
                : username.strip();

        // Create a username-specific key
        String user = USERNAME.matcher(name).matches()
                ? "user:" + name.toLowerCase(Locale.ROOT)
                : null;

        // Check the IP address limit
        int wait = delay(ip, IP_LIMIT, now);

        // Check the username limit
        if (user != null) {

            wait = Math.max(
                    wait,
                    delay(user, USER_LIMIT, now));
        }

        // Prevent unlimited memory consumption
        if (pending.size() >= MAX_PENDING) {

            wait = Math.max(
                    wait,
                    secondsLeft(
                            pending.getFirst().time(),
                            now));
        }

        // Reject requests that exceed a limit
        if (wait > 0) {
            return wait;
        }

        // Record the admitted request
        pending.addLast(
                new Attempt(now, ip, user));

        // Record the IP timestamp
        times.computeIfAbsent(
                ip,
                k -> new ArrayDeque<>())
                .addLast(now);

        // Record the username timestamp
        if (user != null) {

            times.computeIfAbsent(
                    user,
                    k -> new ArrayDeque<>())
                    .addLast(now);
        }

        // Allow authentication to continue
        return 0;
    }

    // Calculate the waiting period for a particular key
    private int delay(
            String key,
            int limit,
            long now) {

        Deque<Long> entries = times.get(key);

        if (entries == null || entries.size() < limit) {
            return 0;
        }

        return secondsLeft(
                entries.getFirst(),
                now);
    }

    // Convert remaining nanoseconds into whole seconds
    private int secondsLeft(
            long oldest,
            long now) {

        long remaining = WINDOW - (now - oldest);

        return (int) (
                (remaining + SECOND - 1) / SECOND);
    }

    // Remove an expired timestamp
    private void expire(String key) {

        Deque<Long> entries = times.get(key);

        entries.removeFirst();

        // Remove unused keys from memory
        if (entries.isEmpty()) {
            times.remove(key);
        }
    }
}