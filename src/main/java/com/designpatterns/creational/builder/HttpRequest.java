package com.designpatterns.creational.builder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable HTTP request assembled step by step with a fluent {@link Builder}.
 * <p>
 * The request never changes after {@link Builder#build()}, so it can be shared between
 * threads and stored as configuration. All validation happens in one place, at build time,
 * which means an {@code HttpRequest} instance is always valid.
 */
public final class HttpRequest {

    /**
     * Supported HTTP methods.
     */
    public enum Method {
        GET, POST, PUT, DELETE
    }

    private final Method method;
    private final String url;
    private final Map<String, String> headers;
    private final String body;
    private final int timeoutMillis;
    private final int maxRetries;

    private HttpRequest(Builder builder) {
        this.method = builder.method;
        this.url = builder.url;
        // Defensive copy: later changes to the builder must not leak into a built request
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(builder.headers));
        this.body = builder.body;
        this.timeoutMillis = builder.timeoutMillis;
        this.maxRetries = builder.maxRetries;
    }

    /**
     * Creates a new builder with no URL set yet.
     *
     * @return a fresh builder
     */
    public static Builder newBuilder() {
        return new Builder();
    }

    public Method getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    /**
     * @return an unmodifiable view of the request headers
     */
    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public int getTimeoutMillis() {
        return timeoutMillis;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Starts a builder pre-filled with this request's values.
     * The original request is untouched, so a derived request never mutates the one it came from.
     *
     * @return a builder seeded from this request
     */
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.method = this.method;
        builder.url = this.url;
        builder.headers.putAll(this.headers);
        builder.body = this.body;
        builder.timeoutMillis = this.timeoutMillis;
        builder.maxRetries = this.maxRetries;
        return builder;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof HttpRequest)) {
            return false;
        }
        HttpRequest that = (HttpRequest) other;
        return timeoutMillis == that.timeoutMillis
                && maxRetries == that.maxRetries
                && method == that.method
                && url.equals(that.url)
                && headers.equals(that.headers)
                && Objects.equals(body, that.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(method, url, headers, body, timeoutMillis, maxRetries);
    }

    @Override
    public String toString() {
        return method + " " + url
                + " [headers=" + headers.size()
                + ", timeout=" + timeoutMillis + "ms"
                + ", retries=" + maxRetries
                + (body == null ? "" : ", body=" + body.length() + " chars")
                + "]";
    }

    /**
     * Fluent builder for {@link HttpRequest}.
     * Optional values get sensible defaults; required values are checked in {@link #build()}.
     */
    public static final class Builder {

        /** Upper bound so a bad configuration cannot turn one call into a retry storm. */
        private static final int MAX_ALLOWED_RETRIES = 5;
        private static final int DEFAULT_TIMEOUT_MILLIS = 5_000;

        private Method method = Method.GET;
        private String url;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private String body;
        private int timeoutMillis = DEFAULT_TIMEOUT_MILLIS;
        private int maxRetries = 0;

        private Builder() {
        }

        public Builder method(Method method) {
            this.method = Objects.requireNonNull(method, "HTTP method cannot be null");
            return this;
        }

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        /**
         * Adds one header. Repeated calls with the same name replace the earlier value,
         * matching how most HTTP clients treat headers.
         */
        public Builder header(String name, String value) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Header name cannot be blank");
            }
            if (value == null) {
                throw new IllegalArgumentException("Header value cannot be null for " + name);
            }
            this.headers.put(name, value);
            return this;
        }

        public Builder headers(Map<String, String> headers) {
            if (headers != null) {
                headers.forEach(this::header);
            }
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder timeoutMillis(int timeoutMillis) {
            this.timeoutMillis = timeoutMillis;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Validates the whole configuration and creates the immutable request.
         *
         * @return a valid, immutable request
         * @throws IllegalArgumentException if a required value is missing or a value is out of range
         */
        public HttpRequest build() {
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("URL is required");
            }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                throw new IllegalArgumentException("URL must start with http:// or https://: " + url);
            }
            if (timeoutMillis <= 0) {
                throw new IllegalArgumentException("Timeout must be positive: " + timeoutMillis);
            }
            if (maxRetries < 0 || maxRetries > MAX_ALLOWED_RETRIES) {
                throw new IllegalArgumentException(
                        "Retries must be between 0 and " + MAX_ALLOWED_RETRIES + ": " + maxRetries);
            }
            if (body != null && (method == Method.GET || method == Method.DELETE)) {
                throw new IllegalArgumentException(method + " requests cannot carry a body");
            }
            return new HttpRequest(this);
        }
    }
}
