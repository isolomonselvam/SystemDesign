package com.designpatterns.system.cache;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A bounded cache that evicts the least recently used entry when it is full, with an optional
 * time to live stamped on each entry as it is written.
 * <p>
 * The backing map is a {@link LinkedHashMap} in access order, so a read moves an entry to the
 * most-recently-used end and the eldest entry is always the least recently used one.
 * Expired entries are removed lazily, when they are read; a cache that is written but never read
 * will still hold them until something else evicts them.
 *
 * @param <K> key type
 * @param <V> value type
 */
public class LruCache<K, V> implements Cache<K, V> {

    private final int capacity;
    private final Duration ttl;
    private final Clock clock;
    private final Map<K, Entry<V>> entries;

    private long hits = 0;
    private long misses = 0;
    private long evictions = 0;
    private long expirations = 0;

    /**
     * Creates a cache with no expiry.
     *
     * @param capacity the maximum number of entries, at least 1
     */
    public LruCache(int capacity) {
        this(capacity, null, Clock.systemUTC());
    }

    /**
     * @param capacity the maximum number of entries, at least 1
     * @param ttl      how long an entry stays valid, or null for no expiry
     * @param clock    the clock used to evaluate expiry
     */
    public LruCache(int capacity, Duration ttl, Clock clock) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1: " + capacity);
        }
        if (ttl != null && (ttl.isZero() || ttl.isNegative())) {
            throw new IllegalArgumentException("TTL must be positive when set");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock cannot be null");
        }
        this.capacity = capacity;
        this.ttl = ttl;
        this.clock = clock;
        this.entries = new LinkedHashMap<K, Entry<V>>(16, 0.75f, true) {
            private static final long serialVersionUID = 1L;

            @Override
            protected boolean removeEldestEntry(Map.Entry<K, Entry<V>> eldest) {
                boolean full = size() > capacity;
                if (full) {
                    evictions++;
                }
                return full;
            }
        };
    }

    @Override
    public V get(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        Entry<V> entry = entries.get(key);
        if (entry == null) {
            misses++;
            return null;
        }
        if (entry.isExpired(clock.instant())) {
            entries.remove(key);
            expirations++;
            misses++;
            return null;
        }
        hits++;
        return entry.value;
    }

    @Override
    public void put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }
        Instant expiresAt = ttl == null ? null : clock.instant().plus(ttl);
        entries.put(key, new Entry<>(value, expiresAt));
    }

    @Override
    public boolean remove(K key) {
        return entries.remove(key) != null;
    }

    @Override
    public int size() {
        return entries.size();
    }

    /**
     * Reads through the cache: returns the cached value, or loads it, stores it, and returns it.
     *
     * @param key    the key to look up
     * @param loader how to produce the value on a miss
     * @return the cached or freshly loaded value
     */
    public V getOrLoad(K key, Function<K, V> loader) {
        if (loader == null) {
            throw new IllegalArgumentException("Loader cannot be null");
        }
        V cached = get(key);
        if (cached != null) {
            return cached;
        }
        V loaded = loader.apply(key);
        if (loaded != null) {
            put(key, loaded);
        }
        return loaded;
    }

    /**
     * @return the keys from least recently used to most recently used
     */
    public List<K> keysInOrder() {
        return new ArrayList<>(entries.keySet());
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public CacheStats getStats() {
        return new CacheStats(hits, misses, evictions, expirations);
    }

    /**
     * One cached value, with the instant it expires (null means never).
     */
    private static final class Entry<V> {

        private final V value;
        private final Instant expiresAt;

        private Entry(V value, Instant expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }

        private boolean isExpired(Instant now) {
            return expiresAt != null && !now.isBefore(expiresAt);
        }
    }
}
