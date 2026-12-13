package com.designpatterns.creational.builder;

/**
 * Demo class to demonstrate the Builder pattern.
 * Shows step-by-step construction, defaults, and build-time validation.
 */
public class BuilderDemo {

    public static void main(String[] args) {
        System.out.println("=== Builder Pattern Demo ===\n");

        System.out.println("1. Minimal request (defaults fill in the rest):");
        HttpRequest health = HttpRequest.newBuilder()
                .url("https://api.example.com/health")
                .build();
        System.out.println("   " + health);
        System.out.println("   Defaults -> method=" + health.getMethod()
                + ", timeout=" + health.getTimeoutMillis()
                + "ms, retries=" + health.getMaxRetries());

        System.out.println("\n2. Fully configured POST:");
        HttpRequest createOrder = HttpRequest.newBuilder()
                .method(HttpRequest.Method.POST)
                .url("https://api.example.com/orders")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer token-123")
                .body("{\"sku\":\"BOOK-1\",\"quantity\":2}")
                .timeoutMillis(10_000)
                .maxRetries(3)
                .build();
        System.out.println("   " + createOrder);
        System.out.println("   Headers: " + createOrder.getHeaders());

        System.out.println("\n3. Deriving a variant without touching the original:");
        HttpRequest retryable = createOrder.toBuilder()
                .maxRetries(5)
                .header("X-Trace-Id", "abc-123")
                .build();
        System.out.println("   original: " + createOrder);
        System.out.println("   derived:  " + retryable);

        System.out.println("\n4. Build-time validation rejects invalid requests:");
        try {
            HttpRequest.newBuilder()
                    .url("api.example.com/orders")
                    .build();
        } catch (IllegalArgumentException e) {
            System.out.println("   Expected error: " + e.getMessage());
        }
        try {
            HttpRequest.newBuilder()
                    .url("https://api.example.com/orders")
                    .body("payload")
                    .build();
        } catch (IllegalArgumentException e) {
            System.out.println("   Expected error: " + e.getMessage());
        }

        System.out.println("\n=== Builder Pattern Demo Complete ===");
    }
}
