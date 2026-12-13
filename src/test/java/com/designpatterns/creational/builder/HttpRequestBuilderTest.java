package com.designpatterns.creational.builder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

/**
 * Unit tests for the Builder pattern implementation.
 */
class HttpRequestBuilderTest {

    @Test
    @DisplayName("Should apply defaults for optional values")
    void testDefaults() {
        HttpRequest request = HttpRequest.newBuilder()
                .url("https://api.example.com/health")
                .build();

        assertEquals(HttpRequest.Method.GET, request.getMethod());
        assertEquals("https://api.example.com/health", request.getUrl());
        assertEquals(5_000, request.getTimeoutMillis());
        assertEquals(0, request.getMaxRetries());
        assertNull(request.getBody());
        assertTrue(request.getHeaders().isEmpty());
    }

    @Test
    @DisplayName("Should keep every configured value")
    void testFullyConfiguredRequest() {
        HttpRequest request = HttpRequest.newBuilder()
                .method(HttpRequest.Method.POST)
                .url("https://api.example.com/orders")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer token-123")
                .body("{\"sku\":\"BOOK-1\"}")
                .timeoutMillis(10_000)
                .maxRetries(3)
                .build();

        assertEquals(HttpRequest.Method.POST, request.getMethod());
        assertEquals(2, request.getHeaders().size());
        assertEquals("application/json", request.getHeaders().get("Content-Type"));
        assertEquals("{\"sku\":\"BOOK-1\"}", request.getBody());
        assertEquals(10_000, request.getTimeoutMillis());
        assertEquals(3, request.getMaxRetries());
    }

    @Test
    @DisplayName("Should reject a request without a URL")
    void testMissingUrl() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().build());
        assertTrue(error.getMessage().contains("URL is required"));
    }

    @Test
    @DisplayName("Should reject a blank URL")
    void testBlankUrl() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("   ").build());
    }

    @Test
    @DisplayName("Should reject a URL without an HTTP scheme")
    void testUrlWithoutScheme() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("api.example.com/orders").build());
        assertTrue(error.getMessage().contains("must start with http"));
    }

    @Test
    @DisplayName("Should reject a non-positive timeout")
    void testInvalidTimeout() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("https://api.example.com").timeoutMillis(0).build());
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("https://api.example.com").timeoutMillis(-1).build());
    }

    @Test
    @DisplayName("Should reject a retry count outside the allowed range")
    void testInvalidRetries() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("https://api.example.com").maxRetries(-1).build());
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("https://api.example.com").maxRetries(6).build());
    }

    @Test
    @DisplayName("Should reject a body on GET and DELETE")
    void testBodyOnBodylessMethods() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().url("https://api.example.com").body("x").build());
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder()
                        .method(HttpRequest.Method.DELETE)
                        .url("https://api.example.com")
                        .body("x")
                        .build());
    }

    @Test
    @DisplayName("Should reject blank header names and null header values")
    void testHeaderValidation() {
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().header("", "value"));
        assertThrows(IllegalArgumentException.class,
                () -> HttpRequest.newBuilder().header("X-Test", null));
    }

    @Test
    @DisplayName("Should not let later builder changes leak into a built request")
    void testBuilderChangesDoNotMutateBuiltRequest() {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .url("https://api.example.com/orders")
                .header("X-Request-Id", "one");
        HttpRequest first = builder.build();

        builder.header("X-Request-Id", "two").header("X-Added", "yes");
        HttpRequest second = builder.build();

        assertEquals("one", first.getHeaders().get("X-Request-Id"));
        assertFalse(first.getHeaders().containsKey("X-Added"));
        assertEquals("two", second.getHeaders().get("X-Request-Id"));
        assertEquals(1, first.getHeaders().size());
    }

    @Test
    @DisplayName("Should expose headers as an unmodifiable map")
    void testHeadersAreUnmodifiable() {
        HttpRequest request = HttpRequest.newBuilder()
                .url("https://api.example.com")
                .header("X-Test", "value")
                .build();

        Map<String, String> headers = request.getHeaders();
        assertThrows(UnsupportedOperationException.class, () -> headers.put("X-Other", "value"));
    }

    @Test
    @DisplayName("Should derive a variant without changing the original")
    void testToBuilderIsolation() {
        HttpRequest original = HttpRequest.newBuilder()
                .url("https://api.example.com/orders")
                .header("Authorization", "Bearer token-123")
                .maxRetries(1)
                .build();

        HttpRequest derived = original.toBuilder()
                .maxRetries(5)
                .header("X-Trace-Id", "abc-123")
                .build();

        assertEquals(1, original.getMaxRetries());
        assertFalse(original.getHeaders().containsKey("X-Trace-Id"));
        assertEquals(5, derived.getMaxRetries());
        assertEquals("abc-123", derived.getHeaders().get("X-Trace-Id"));
        assertEquals("Bearer token-123", derived.getHeaders().get("Authorization"));
    }

    @Test
    @DisplayName("Should treat requests with identical configuration as equal")
    void testEquality() {
        HttpRequest first = HttpRequest.newBuilder()
                .url("https://api.example.com/orders")
                .header("Accept", "application/json")
                .build();
        HttpRequest second = HttpRequest.newBuilder()
                .url("https://api.example.com/orders")
                .header("Accept", "application/json")
                .build();
        HttpRequest different = HttpRequest.newBuilder()
                .url("https://api.example.com/orders")
                .header("Accept", "text/plain")
                .build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }
}
