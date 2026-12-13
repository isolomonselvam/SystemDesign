# Cache

## 📖 Overview

A cache keeps frequently read data in memory so the next read is cheap. The hard parts are not the map: they are what to throw away when it is full, how long an entry stays valid, and knowing whether the cache is actually helping. This implementation is a bounded LRU cache with optional time to live and real counters.

## 🎯 Intent

- Avoid repeated expensive reads (database, network, computation)
- Bound memory use by evicting the least recently used entry
- Expire stale data instead of serving it forever
- Measure effectiveness instead of assuming it

## 🏗️ Structure

```
Cache<K,V> (interface)
└── LruCache<K,V>
    ├── LinkedHashMap in access order   (LRU order comes from this)
    ├── optional TTL, stamped on each entry
    └── counters: hits, misses, evictions, expirations

CacheStats  (snapshot: hits, misses, hit ratio, evictions, expirations)
```

## 🔧 Components

### 1. `Cache<K, V>`
- `get`, `put`, `remove`, `size`, `getStats`

### 2. `LruCache<K, V>`
- Backed by a `LinkedHashMap` with access order, so a read moves an entry to the newest end and the eldest entry is the least recently used
- `removeEldestEntry` evicts when the size passes capacity and counts the eviction
- With a TTL set, each entry stores its expiry instant; an expired entry is dropped on read and counted as an expiration
- `getOrLoad(key, loader)` is the read-through helper: a hit returns, a miss loads and stores

### 3. `CacheStats`
- Hits, misses, evictions, expirations, and the hit ratio
- This is what turns "we added a cache" into "the cache served 67% of lookups"

## 💡 Key Features

- **True LRU**: reading an entry protects it from eviction, and the tests assert the exact key order
- **Bounded memory**: the map can never exceed capacity
- **Optional TTL**: lazy expiry keeps writes cheap; expired entries are removed when read
- **Injected clock**: TTL is tested by advancing a clock, not by sleeping
- **Measured**: every hit, miss, eviction, and expiry is counted

## 🚀 Usage Example

```java
LruCache<String, Profile> profiles = new LruCache<>(1_000, Duration.ofMinutes(5), Clock.systemUTC());

Profile profile = profiles.getOrLoad(userId, id -> repository.load(id));

System.out.println(profiles.getStats());  // hits=..., misses=..., hitRatio=0.87
```

## ✅ Advantages

1. **Large latency win** for repeated reads
2. **Predictable memory**: capacity is a hard bound
3. **Staleness control**: TTL stops old data living forever
4. **Observable**: the hit ratio tells you whether the capacity is right

## ❌ Disadvantages

1. **Invalidation is hard**: TTL is a guess, and write-through or explicit invalidation is often needed as well
2. **Lazy expiry means expired entries can linger** until they are read or evicted
3. **Per-process**: each instance has its own cache, so a fleet has a fleet's worth of stale copies
4. **No stampede control**: many simultaneous misses on one key all load at once

## 🎭 Real-World Applications

- Read-through caches in front of a database (Redis, Caffeine, Guava)
- HTTP response caching and CDN edge caches
- DNS resolution caches
- Computed values, such as rendered pages or aggregations

## 🧪 Testing

```bash
mvn test -Dtest="*LruCache*"
./run-demo.sh cache
```

The tests assert the exact eviction order, that a read refreshes recency, that TTL expiry drops and counts entries, the hit and miss counters, the read-through helper, and configuration validation.

## 📚 Related Patterns

- **Proxy**: a caching proxy puts a cache behind an unchanged interface
- **Flyweight**: shares objects instead of caching results
- **Circuit Breaker**: a stale cache is a common fallback when a dependency is open
