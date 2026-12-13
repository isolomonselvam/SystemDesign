# Builder Pattern

## 📖 Overview

The Builder Pattern is a creational pattern that constructs a complex object step by step. It separates the construction of an object from its representation, so the same construction process can produce different configurations without a constructor with fifteen parameters.

## 🎯 Intent

- Build a complex object one decision at a time
- Keep the finished object immutable and always valid
- Replace telescoping constructors and boolean flags with named steps
- Validate everything in one place, at `build()`

## 🏗️ Structure

```
HttpRequest (immutable product)
└── HttpRequest.Builder (fluent builder)
    ├── method(Method)
    ├── url(String)             [required]
    ├── header(String, String)
    ├── body(String)
    ├── timeoutMillis(int)      [default 5000]
    ├── maxRetries(int)         [default 0]
    ├── toBuilder()             [derive a variant]
    └── build()                 [validates and freezes]
```

## 🔧 Components

### 1. Product (`HttpRequest`)
- `final` class, every field `private final`
- Constructor is private, so the only way in is the builder
- Headers are defensively copied and exposed unmodifiable

### 2. Builder (`HttpRequest.Builder`)
- Optional values have defaults: `GET`, 5000 ms timeout, no retries
- `url` is the only required value, checked in `build()`
- `build()` rejects a missing URL, a non-HTTP URL, a non-positive timeout, retries outside 0-5, and a body on `GET`/`DELETE`

### 3. Derived requests (`toBuilder()`)
- Copies the current state into a new builder
- The original request is never modified, so one configured request can be the template for several variants

## 💡 Key Features

- **Immutability**: after `build()` the object cannot change, so it is safe to share
- **Fail fast**: an invalid request is rejected at build time, not when the call is sent
- **Readable call sites**: `.header("Authorization", token)` instead of a five-argument constructor
- **Defensive copying**: mutating the builder after `build()` does not affect the built request

## 🚀 Usage Example

```java
HttpRequest request = HttpRequest.newBuilder()
        .method(HttpRequest.Method.POST)
        .url("https://api.example.com/orders")
        .header("Content-Type", "application/json")
        .body("{\"sku\":\"BOOK-1\",\"quantity\":2}")
        .timeoutMillis(10_000)
        .maxRetries(3)
        .build();

// A variant that retries more, without touching the original
HttpRequest aggressive = request.toBuilder().maxRetries(5).build();
```

## ✅ Advantages

1. **No telescoping constructors**: named steps replace positional arguments
2. **Always-valid objects**: validation lives in `build()`, so nothing half-configured escapes
3. **Immutable results**: safe sharing, safe caching, no defensive copying at call sites
4. **Extensible**: adding an optional field does not change any existing call site

## ❌ Disadvantages

1. **More code**: a builder doubles the class count for simple objects
2. **Two-step creation**: callers must remember `build()`
3. **Partial mutation risk**: a builder is mutable by design, so it should not be shared between threads

## 🎭 Real-World Applications

- HTTP request libraries (OkHttp, Apache HttpClient)
- `StringBuilder`, `Stream.Builder`
- Test data builders for fixtures
- Configuration objects for clients and connection pools
- Protobuf and other generated message builders

## 🧪 Testing

```bash
mvn test -Dtest="*HttpRequest*"
./run-demo.sh builder
```

The tests cover defaults, every required-field and range validation, header immutability, and `toBuilder()` isolation from the original.

## 📚 Related Patterns

- **Prototype**: copies an existing object instead of rebuilding it step by step
- **Factory Method**: creates a whole family of objects in one call
- **Fluent Interface**: the technique the builder itself uses
