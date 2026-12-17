package dev.mikzyy.atlas.time;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class Cooldown<K> {

    private final Map<K, Long> expirations = new ConcurrentHashMap<>();
    private final AtomicInteger writes = new AtomicInteger();
    private final Duration defaultDuration;

    public Cooldown() {
        this.defaultDuration = null;
    }

    public Cooldown(Duration defaultDuration) {
        this.defaultDuration = Objects.requireNonNull(defaultDuration, "defaultDuration");
    }

    public boolean tryUse(K key) {
        if (defaultDuration == null) {
            throw new IllegalStateException("No default duration set.");
        }
        return tryUse(key, defaultDuration);
    }

    public boolean tryUse(K key, Duration duration) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(duration, "duration");

        if (duration.isNegative() || duration.isZero()) {
            expirations.remove(key);
            return true;
        }

        long now = System.nanoTime();
        long newExpiry = now + duration.toNanos();
        Long result = expirations.compute(key, (k, expiry) ->
                (expiry == null || now - expiry >= 0L) ? newExpiry : expiry
        );

        if (result == newExpiry) {
            cleanupIfNeeded(now);
            return true;
        }
        return false;
    }

    public boolean ifReady(K key, Runnable action) {
        Objects.requireNonNull(action, "action");
        if (tryUse(key)) {
            action.run();
            return true;
        }
        return false;
    }

    public boolean ifReady(K key, Duration duration, Runnable action) {
        Objects.requireNonNull(action, "action");
        if (tryUse(key, duration)) {
            action.run();
            return true;
        }
        return false;
    }

    public void set(K key) {
        if (defaultDuration == null) {
            throw new IllegalStateException("No default duration set.");
        }
        set(key, defaultDuration);
    }

    public void set(K key, Duration duration) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(duration, "duration");

        if (duration.isNegative() || duration.isZero()) {
            expirations.remove(key);
            return;
        }

        long now = System.nanoTime();
        expirations.put(key, now + duration.toNanos());
        cleanupIfNeeded(now);
    }

    public boolean isOnCooldown(K key) {
        return !getRemaining(key).isZero();
    }

    public Duration getRemaining(K key) {
        Objects.requireNonNull(key, "key");
        Long expiry = expirations.get(key);
        if (expiry == null) {
            return Duration.ZERO;
        }

        long remainingNanos = expiry - System.nanoTime();
        if (remainingNanos <= 0L) {
            expirations.remove(key, expiry);
            return Duration.ZERO;
        }
        return Duration.ofNanos(remainingNanos);
    }

    public void reset(K key) {
        Objects.requireNonNull(key, "key");
        expirations.remove(key);
    }

    public void clear() {
        expirations.clear();
    }

    private void cleanupIfNeeded(long now) {
        if (writes.incrementAndGet() >= 256) {
            writes.set(0);
            expirations.entrySet().removeIf(e -> now - e.getValue() >= 0L);
        }
    }
}