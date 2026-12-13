package com.designpatterns.structural.proxy;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Virtual + caching proxy.
 * <p>
 * Two jobs, both invisible to the client: the real data source is not created until the first
 * fetch (virtual proxy), and a value fetched once is served from the cache afterwards.
 * Every call the proxy absorbs is a call the real source never sees.
 */
public class CachingDataSourceProxy implements DataSource {

    private final Supplier<DataSource> targetFactory;
    private final Map<String, String> cache = new HashMap<>();

    private DataSource target;
    private int hits = 0;
    private int misses = 0;

    /**
     * @param targetFactory creates the real data source on first use. Nothing is created at construction time.
     */
    public CachingDataSourceProxy(Supplier<DataSource> targetFactory) {
        if (targetFactory == null) {
            throw new IllegalArgumentException("Target factory cannot be null");
        }
        this.targetFactory = targetFactory;
    }

    @Override
    public String fetch(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Key cannot be blank");
        }
        if (cache.containsKey(key)) {
            hits++;
            return cache.get(key);
        }
        misses++;
        String value = target().fetch(key);
        cache.put(key, value);
        return value;
    }

    private DataSource target() {
        if (target == null) {
            target = targetFactory.get();
        }
        return target;
    }

    /**
     * @return true once the real data source has been created
     */
    public boolean isInitialized() {
        return target != null;
    }

    /**
     * Drops one cached entry so the next fetch goes to the real source.
     *
     * @param key the record key
     */
    public void invalidate(String key) {
        cache.remove(key);
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getCacheSize() {
        return cache.size();
    }

    public void clearCache() {
        cache.clear();
    }
}
