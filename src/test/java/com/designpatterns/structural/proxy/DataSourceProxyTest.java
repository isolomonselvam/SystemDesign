package com.designpatterns.structural.proxy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Proxy pattern implementation.
 */
class DataSourceProxyTest {

    private RealDataSource real;

    @BeforeEach
    void setUp() {
        real = new RealDataSource();
        real.put("user:1", "Alice");
    }

    @Test
    @DisplayName("Should not create the real source before the first fetch")
    void testLazyInitialization() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

        assertFalse(proxy.isInitialized());
        assertEquals(0, real.getFetchCount());

        proxy.fetch("user:1");

        assertTrue(proxy.isInitialized());
        assertEquals(1, real.getFetchCount());
    }

    @Test
    @DisplayName("Should return the value from the real source on a miss")
    void testMissGoesToRealSource() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

        assertEquals("Alice", proxy.fetch("user:1"));
        assertEquals(1, proxy.getMisses());
        assertEquals(0, proxy.getHits());
    }

    @Test
    @DisplayName("Should serve a repeated key from the cache")
    void testCacheHitDoesNotReachRealSource() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

        proxy.fetch("user:1");
        String second = proxy.fetch("user:1");
        String third = proxy.fetch("user:1");

        assertEquals("Alice", second);
        assertEquals("Alice", third);
        assertEquals(1, real.getFetchCount(), "Only the first call should reach the real source");
        assertEquals(2, proxy.getHits());
        assertEquals(1, proxy.getMisses());
    }

    @Test
    @DisplayName("Should cache each key separately")
    void testDifferentKeysAreFetchedSeparately() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

        proxy.fetch("user:1");
        proxy.fetch("user:2");

        assertEquals(2, real.getFetchCount());
        assertEquals(2, proxy.getCacheSize());
        assertEquals("value-for-user:2", proxy.fetch("user:2"));
        assertEquals(2, real.getFetchCount());
    }

    @Test
    @DisplayName("Should refetch after an entry is invalidated")
    void testInvalidate() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);
        proxy.fetch("user:1");
        assertEquals(1, real.getFetchCount());

        proxy.invalidate("user:1");
        proxy.fetch("user:1");

        assertEquals(2, real.getFetchCount());
        assertEquals(1, proxy.getCacheSize());
    }

    @Test
    @DisplayName("Should drop every cached entry on clearCache")
    void testClearCache() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);
        proxy.fetch("user:1");
        proxy.fetch("user:2");

        proxy.clearCache();

        assertEquals(0, proxy.getCacheSize());
        proxy.fetch("user:1");
        assertEquals(3, real.getFetchCount());
    }

    @Test
    @DisplayName("Should create the real source only once")
    void testRealSourceCreatedOnce() {
        int[] creations = {0};
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> {
            creations[0]++;
            return real;
        });

        proxy.fetch("user:1");
        proxy.fetch("user:2");
        proxy.fetch("user:3");

        assertEquals(1, creations[0]);
    }

    @Test
    @DisplayName("Should reject blank keys")
    void testBlankKey() {
        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

        assertThrows(IllegalArgumentException.class, () -> proxy.fetch(""));
        assertThrows(IllegalArgumentException.class, () -> proxy.fetch(null));
    }

    @Test
    @DisplayName("Should reject a null target factory")
    void testNullFactory() {
        assertThrows(IllegalArgumentException.class, () -> new CachingDataSourceProxy(null));
    }

    @Test
    @DisplayName("Should forward a call for an admin role")
    void testProtectionProxyAllowsAdmin() {
        DataSource guarded = new AccessControlledDataSource(real, AccessControlledDataSource.Role.ADMIN);

        assertEquals("Alice", guarded.fetch("user:1"));
        assertEquals(1, real.getFetchCount());
    }

    @Test
    @DisplayName("Should refuse a call for a non-admin role")
    void testProtectionProxyRefusesAnalyst() {
        DataSource guarded = new AccessControlledDataSource(real, AccessControlledDataSource.Role.ANALYST);

        SecurityException error = assertThrows(SecurityException.class, () -> guarded.fetch("user:1"));
        assertTrue(error.getMessage().contains("ANALYST"));
        assertEquals(0, real.getFetchCount(), "A refused call must never reach the real source");
    }

    @Test
    @DisplayName("Should default to the least privileged role when the role is null")
    void testProtectionProxyNullRoleDefaultsToAnalyst() {
        AccessControlledDataSource guarded = new AccessControlledDataSource(real, null);

        assertEquals(AccessControlledDataSource.Role.ANALYST, guarded.getRole());
        assertThrows(SecurityException.class, () -> guarded.fetch("user:1"));
    }

    @Test
    @DisplayName("Should reject a null target for the protection proxy")
    void testProtectionProxyNullTarget() {
        assertThrows(IllegalArgumentException.class,
                () -> new AccessControlledDataSource(null, AccessControlledDataSource.Role.ADMIN));
    }

    @Test
    @DisplayName("Should compose a protection proxy around a caching proxy")
    void testProxyComposition() {
        CachingDataSourceProxy caching = new CachingDataSourceProxy(() -> real);
        DataSource guarded = new AccessControlledDataSource(caching, AccessControlledDataSource.Role.ADMIN);

        guarded.fetch("user:1");
        guarded.fetch("user:1");

        assertEquals(1, real.getFetchCount());
        assertEquals(1, caching.getHits());
    }
}
