package com.designpatterns.system.cache;

/**
 * A key-value cache with a bounded size.
 * Implementations decide what to evict when the bound is reached and how long an entry lives.
 *
 * @param <K> key type
 * @param <V> value type
 */
public interface Cache<K, V> {

    /**
     * Reads a value.
     *
     * @param key the key to look up
     * @return the cached value, or null if it is absent or has expired
     */
    V get(K key);

    /**
     * Stores a value.
     *
     * @param key   the key
     * @param value the value
     */
    void put(K key, V value);

    /**
     * Removes an entry.
     *
     * @param key the key to remove
     * @return true if the key was present
     */
    boolean remove(K key);

    /**
     * @return the number of entries currently held
     */
    int size();

    /**
     * @return a snapshot of hit, miss, eviction, and expiry counters
     */
    CacheStats getStats();
}
