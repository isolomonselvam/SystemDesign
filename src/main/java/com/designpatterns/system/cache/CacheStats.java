package com.designpatterns.system.cache;

/**
 * A snapshot of cache counters. Used to prove the cache is doing its job and to tune its size.
 */
public class CacheStats {

    private final long hits;
    private final long misses;
    private final long evictions;
    private final long expirations;

    public CacheStats(long hits, long misses, long evictions, long expirations) {
        this.hits = hits;
        this.misses = misses;
        this.evictions = evictions;
        this.expirations = expirations;
    }

    public long getHits() {
        return hits;
    }

    public long getMisses() {
        return misses;
    }

    /**
     * @return entries removed to make room for newer ones
     */
    public long getEvictions() {
        return evictions;
    }

    /**
     * @return entries dropped because their time to live ran out
     */
    public long getExpirations() {
        return expirations;
    }

    /**
     * @return hits divided by lookups, or 0 if nothing has been looked up yet
     */
    public double getHitRatio() {
        long lookups = hits + misses;
        return lookups == 0 ? 0.0 : (double) hits / lookups;
    }

    @Override
    public String toString() {
        return String.format("hits=%d, misses=%d, hitRatio=%.2f, evictions=%d, expirations=%d",
                hits, misses, getHitRatio(), evictions, expirations);
    }
}
