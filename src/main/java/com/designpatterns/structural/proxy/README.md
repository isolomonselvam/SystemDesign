# Proxy Pattern

## 📖 Overview

A Proxy is a stand-in for another object that implements the same interface. The client talks to the proxy as if it were the real thing, and the proxy decides whether to forward the call, answer it from somewhere cheaper, or refuse it.

## 🎯 Intent

- Control access to an object without changing the client
- Avoid creating or calling an expensive object until it is actually needed
- Add a cross-cutting check (permissions, caching) in front of an existing service

## 🏗️ Structure

```
DataSource (interface)
├── RealDataSource              the real subject
├── CachingDataSourceProxy      virtual + caching proxy
└── AccessControlledDataSource  protection proxy
```

## 🔧 Components

### 1. Subject (`DataSource`)
- `fetch(String key)` is the only thing clients know about

### 2. Real subject (`RealDataSource`)
- Holds the data and counts how often it is actually hit, which is what makes proxy behaviour provable

### 3. Caching / virtual proxy (`CachingDataSourceProxy`)
- Takes a `Supplier<DataSource>`, so the real source is not created until the first fetch
- Serves repeated keys from an internal cache
- Tracks hits and misses; `invalidate(key)` forces a fresh read

### 4. Protection proxy (`AccessControlledDataSource`)
- Holds the caller's role and checks it before forwarding
- A refused call throws `SecurityException` and never reaches the real subject

## 💡 Key Features

- **Same interface**: the client code is identical whether it holds a proxy or the real source
- **Lazy creation**: `isInitialized()` is false until the first `fetch`
- **Measured savings**: `getFetchCount()` on the real source shows exactly how many calls the proxy absorbed
- **Access cannot be bypassed by ignoring a result**: the refusal is an exception thrown before delegation

## 🚀 Usage Example

```java
RealDataSource real = new RealDataSource();
CachingDataSourceProxy proxy = new CachingDataSourceProxy(() -> real);

proxy.fetch("user:1");   // miss: creates the real source, reads it
proxy.fetch("user:1");   // hit: real source is not touched
real.getFetchCount();    // 1

DataSource adminView = new AccessControlledDataSource(real, Role.ADMIN);
DataSource analystView = new AccessControlledDataSource(real, Role.ANALYST);
analystView.fetch("user:1");  // throws SecurityException
```

## ✅ Advantages

1. **No client changes**: the proxy is transparent
2. **Real savings**: lazy creation and caching cut work and latency
3. **A single place for policy**: permissions and cache rules live in one class
4. **Composable**: a protection proxy can wrap a caching proxy

## ❌ Disadvantages

1. **Extra indirection** on every call
2. **Cache invalidation** is the hard part, and the proxy now owns it
3. **Latency can move rather than disappear** if the proxy itself becomes a bottleneck

## 🎭 Real-World Applications

- ORM lazy loading (`Hibernate` proxies)
- `java.lang.reflect.Proxy` and AOP-based security or transaction advice
- HTTP caching and CDN proxies
- Virtual proxies for large images or documents
- Remote proxies for RPC stubs

## 🧪 Testing

```bash
mvn test -Dtest="*DataSourceProxy*"
./run-demo.sh proxy
```

The tests prove lazy initialization, cache hits that never reach the real source, cache invalidation, and that a refused role never touches the target.

## 📚 Related Patterns

- **Decorator**: same shape, different intent: a decorator adds behaviour, a proxy controls access
- **Adapter**: changes the interface; a proxy keeps it
- **Facade**: simplifies several interfaces; a proxy stands in for one
