package com.designpatterns.structural.proxy;

/**
 * Demo class to demonstrate the Proxy pattern.
 * Shows a caching/virtual proxy and a protection proxy around the same interface.
 */
public class ProxyDemo {

    public static void main(String[] args) {
        System.out.println("=== Proxy Pattern Demo ===\n");

        System.out.println("1. Virtual + caching proxy");
        RealDataSource real = new RealDataSource();
        real.put("user:1", "Alice");
        real.put("user:2", "Bob");

        CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> {
            System.out.println("   🏗️  Real data source created on first use");
            return real;
        });

        System.out.println("   initialized before first fetch? " + proxy.isInitialized());
        System.out.println("   fetch(user:1) -> " + proxy.fetch("user:1"));
        System.out.println("   fetch(user:1) -> " + proxy.fetch("user:1"));
        System.out.println("   fetch(user:2) -> " + proxy.fetch("user:2"));
        System.out.println("   fetch(user:1) -> " + proxy.fetch("user:1"));
        System.out.println("   real source hits: " + real.getFetchCount()
                + ", proxy hits: " + proxy.getHits()
                + ", proxy misses: " + proxy.getMisses());
        proxy.invalidate("user:2");
        System.out.println("   after invalidate(user:2), fetch -> " + proxy.fetch("user:2"));
        System.out.println("   real source hits: " + real.getFetchCount());

        System.out.println("\n2. Protection proxy");
        DataSource adminView = new AccessControlledDataSource(real, AccessControlledDataSource.Role.ADMIN);
        DataSource analystView = new AccessControlledDataSource(real, AccessControlledDataSource.Role.ANALYST);

        int hitsBefore = real.getFetchCount();
        System.out.println("   admin read: " + adminView.fetch("user:1"));
        try {
            analystView.fetch("user:1");
        } catch (SecurityException e) {
            System.out.println("   analyst read refused: " + e.getMessage());
        }
        System.out.println("   real source hits from these two calls: "
                + (real.getFetchCount() - hitsBefore) + " (the refused call never reached it)");

        System.out.println("\n=== Proxy Pattern Demo Complete ===");
    }
}
