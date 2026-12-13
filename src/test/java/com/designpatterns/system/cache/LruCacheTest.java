package com.designpatterns.system.cache;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Unit tests for the LRU cache implementation.
 * Time is advanced by hand, so these tests never sleep.
 */
class LruCacheTest {

    private MutableClock clock;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    @DisplayName("Should store and return a value")
    void testPutAndGet() {
        LruCache<String, String> cache = new LruCache<>(2);
        cache.put("a", "alpha");

        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
        assertNull(cache.get("missing"));
    }

    @Test
    @DisplayName("Should evict the least recently used entry when full")
    void testLruEviction() {
        LruCache<String, String> cache = new LruCache<>(2);
        cache.put("a", "alpha");
        cache.put("b", "bravo");

        cache.put("c", "charlie");

        assertNull(cache.get("a"), "a was least recently used and should be gone");
        assertEquals("bravo", cache.get("b"));
        assertEquals("charlie", cache.get("c"));
        assertEquals(1, cache.getStats().getEvictions());
    }

    @Test
    @DisplayName("Should protect a recently read entry from eviction")
    void testReadRefreshesRecency() {
        LruCache<String, String> cache = new LruCache<>(2);
        cache.put("a", "alpha");
        cache.put("b", "bravo");

        cache.get("a");
        cache.put("c", "charlie");

        assertEquals(List.of("a", "c"), cache.keysInOrder());
        assertEquals("alpha", cache.get("a"), "a was read, so it must survive");
        assertNull(cache.get("b"), "b became the least recently used entry");
    }

    @Test
    @DisplayName("Should keep the key order from least to most recently used")
    void testKeyOrder() {
        LruCache<String, String> cache = new LruCache<>(3);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.put("c", "3");

        assertEquals(List.of("a", "b", "c"), cache.keysInOrder());

        cache.get("a");
        assertEquals(List.of("b", "c", "a"), cache.keysInOrder());
    }

    @Test
    @DisplayName("Should never exceed its capacity")
    void testCapacityBound() {
        LruCache<Integer, Integer> cache = new LruCache<>(3);

        for (int i = 0; i < 100; i++) {
            cache.put(i, i * 10);
        }

        assertEquals(3, cache.size());
        assertEquals(97, cache.getStats().getEvictions());
        assertEquals(990, cache.get(99));
    }

    @Test
    @DisplayName("Should expire an entry after its time to live")
    void testTtlExpiry() {
        LruCache<String, String> cache = new LruCache<>(5, Duration.ofSeconds(1), clock);
        cache.put("session", "token");

        assertEquals("token", cache.get("session"));

        clock.advance(Duration.ofMillis(999));
        assertEquals("token", cache.get("session"), "Still inside the TTL");

        clock.advance(Duration.ofMillis(1));
        assertNull(cache.get("session"), "The TTL has passed");
        assertEquals(0, cache.size(), "An expired entry is removed when read");
        assertEquals(1, cache.getStats().getExpirations());
    }

    @Test
    @DisplayName("Should not expire entries when no TTL is configured")
    void testNoTtl() {
        LruCache<String, String> cache = new LruCache<>(5);
        cache.put("k", "v");

        clock.advance(Duration.ofDays(365));

        assertEquals("v", cache.get("k"));
        assertEquals(0, cache.getStats().getExpirations());
    }

    @Test
    @DisplayName("Should count hits and misses and report the hit ratio")
    void testStats() {
        LruCache<String, String> cache = new LruCache<>(5);
        cache.put("a", "alpha");

        cache.get("a");
        cache.get("a");
        cache.get("a");
        cache.get("missing");

        CacheStats stats = cache.getStats();
        assertEquals(3, stats.getHits());
        assertEquals(1, stats.getMisses());
        assertEquals(0.75, stats.getHitRatio(), 0.001);
    }

    @Test
    @DisplayName("Should report a zero hit ratio before any lookup")
    void testEmptyStats() {
        LruCache<String, String> cache = new LruCache<>(5);

        assertEquals(0.0, cache.getStats().getHitRatio(), 0.001);
    }

    @Test
    @DisplayName("Should load through the cache only on a miss")
    void testGetOrLoad() {
        LruCache<String, String> cache = new LruCache<>(5);
        AtomicInteger loads = new AtomicInteger();

        String first = cache.getOrLoad("a", key -> {
            loads.incrementAndGet();
            return "value-" + key;
        });
        String second = cache.getOrLoad("a", key -> {
            loads.incrementAndGet();
            return "value-" + key;
        });

        assertEquals("value-a", first);
        assertEquals("value-a", second);
        assertEquals(1, loads.get(), "The second lookup must be served from the cache");
        assertEquals(1, cache.getStats().getHits());
        assertEquals(1, cache.getStats().getMisses());
    }

    @Test
    @DisplayName("Should remove an entry")
    void testRemove() {
        LruCache<String, String> cache = new LruCache<>(5);
        cache.put("a", "alpha");

        assertTrue(cache.remove("a"));
        assertFalse(cache.remove("a"));
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));
    }

    @Test
    @DisplayName("Should reject invalid configuration and arguments")
    void testValidation() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<>(0));
        assertThrows(IllegalArgumentException.class,
                () -> new LruCache<>(1, Duration.ZERO, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new LruCache<>(1, Duration.ofSeconds(-1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new LruCache<>(1, Duration.ofSeconds(1), null));

        LruCache<String, String> cache = new LruCache<>(2);
        assertThrows(IllegalArgumentException.class, () -> cache.put(null, "v"));
        assertThrows(IllegalArgumentException.class, () -> cache.put("k", null));
        assertThrows(IllegalArgumentException.class, () -> cache.get(null));
        assertThrows(IllegalArgumentException.class, () -> cache.getOrLoad("k", null));
    }
}
