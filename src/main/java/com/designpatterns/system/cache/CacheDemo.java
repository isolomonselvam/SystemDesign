package com.designpatterns.system.cache;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demo class to demonstrate the Cache pattern.
 * Shows LRU eviction, the read-through helper, the hit ratio, and expiry.
 */
public class CacheDemo {

    public static void main(String[] args) {
        System.out.println("=== Cache Pattern Demo ===\n");

        System.out.println("1. LRU eviction with capacity 2");
        LruCache<String, String> cache = new LruCache<>(2);
        cache.put("a", "alpha");
        cache.put("b", "bravo");
        System.out.println("   put a, b -> order " + cache.keysInOrder());

        cache.get("a");
        System.out.println("   get(a) -> order " + cache.keysInOrder() + " (a is now most recent)");

        cache.put("c", "charlie");
        System.out.println("   put c -> order " + cache.keysInOrder() + " (b was least recently used)");
        System.out.println("   get(b) -> " + cache.get("b") + " (evicted)");
        System.out.println("   stats: " + cache.getStats());

        System.out.println("\n2. Read-through caching with a slow loader");
        LruCache<String, String> users = new LruCache<>(3);
        AtomicInteger databaseLoads = new AtomicInteger();
        String[] names = {"alice", "bob", "alice", "carol", "alice", "bob"};

        for (String name : names) {
            String profile = users.getOrLoad(name, key -> {
                databaseLoads.incrementAndGet();
                System.out.println("   loading " + key + " from the database");
                return "profile-of-" + key;
            });
            System.out.println("   get(" + name + ") -> " + profile);
        }
        System.out.println("   database loads: " + databaseLoads.get() + " for " + names.length + " lookups");
        System.out.println("   stats: " + users.getStats());

        System.out.println("\n3. Time to live: entries expire 300ms after they are written");
        LruCache<String, String> session = new LruCache<>(10, Duration.ofMillis(300), Clock.systemUTC());
        session.put("token", "abc-123");
        System.out.println("   get(token) -> " + session.get("token"));
        System.out.println("   waiting 350ms...");
        sleep(350);
        System.out.println("   get(token) -> " + session.get("token") + " (expired)");
        System.out.println("   size: " + session.size() + ", stats: " + session.getStats());

        System.out.println("\n4. Why it matters");
        System.out.println("   " + databaseLoads.get() + " database reads instead of " + names.length
                + " because repeated keys were served from memory.");
        System.out.println("   The cache never grows past its capacity, so a hot key set cannot");
        System.out.println("   exhaust memory the way an unbounded map would.");

        System.out.println("\n=== Cache Pattern Demo Complete ===");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
