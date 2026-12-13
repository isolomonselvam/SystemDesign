# Circuit Breaker

## 📖 Overview

A circuit breaker stops a caller from hammering a dependency that is already failing. After a run of failures it opens and rejects calls immediately, then lets a limited number of trial calls through once the open window has passed. It is the pattern that turns a slow cascade of timeouts into a fast, honest failure.

## 🎯 Intent

- Fail fast instead of waiting on a dependency that is known to be unhealthy
- Give a struggling dependency time to recover instead of adding load
- Recover automatically, without a human flipping a switch

## 🏗️ Structure

```
CLOSED ──(failureThreshold consecutive failures)──▶ OPEN
  ▲                                                  │
  │                                        (openDuration passes)
  │                                                  ▼
  └────(successThreshold successes)──────────────  HALF_OPEN
                                                     │
                                        (any failure)│
                                                     ▼
                                                   OPEN
```

## 🔧 Components

### 1. `CircuitBreaker`
- Holds the state, the failure and success thresholds, the open duration, and a `Clock`
- `execute(Supplier<T>)` runs the call, records the outcome, and rejects calls while open

### 2. `CircuitOpenException`
- The fast failure returned while the circuit is open

### 3. `State`
- `CLOSED`, `OPEN`, `HALF_OPEN`

## 💡 Key Features

- **Injected clock**: the open window is tested by advancing a clock, not by sleeping
- **Rejected calls never reach the dependency**: the demo counts attempts to prove it
- **Half-open is a real trial**: `successThreshold` successes close the circuit, a single failure reopens it and restarts the timer
- **Success resets the counter**: two failures, one success, then two more failures do not open a threshold-3 circuit
- **Observable**: state, consecutive failures, half-open successes, total failures, and rejected calls are all readable

## 🚀 Usage Example

```java
CircuitBreaker breaker = new CircuitBreaker(
        "inventory-service", 3, 1, Duration.ofSeconds(10), Clock.systemUTC());

try {
    String stock = breaker.execute(() -> inventoryClient.stockFor("BOOK-1"));
} catch (CircuitOpenException e) {
    // Fast fallback: cached value, default, or a clear error to the caller
    stock = cachedStock.getOrDefault("BOOK-1", "unknown");
}
```

## ✅ Advantages

1. **Fast failure**: callers stop paying the timeout cost of a dead dependency
2. **Protects the dependency**: less traffic while it is unhealthy gives it room to recover
3. **Self healing**: the half-open trial closes the circuit as soon as the dependency is back
4. **Testable**: the clock is a dependency, so the timing rules are deterministic

## ❌ Disadvantages

1. **Tuning**: thresholds and windows depend on the dependency's real behaviour
2. **A shared breaker hides per-instance health**: one bad node can open a circuit for a whole pool
3. **Needs a fallback**: failing fast is only useful if the caller has something to do instead

## 🎭 Real-World Applications

- Resilience4j and Hystrix in Java services
- Envoy and service-mesh outlier detection
- Payment gateway and third-party API clients
- Database connection pools guarding a struggling replica

## 🧪 Testing

```bash
mvn test -Dtest="*CircuitBreaker*"
./run-demo.sh circuitbreaker
```

The tests advance a `MutableClock` instead of sleeping: they prove the circuit opens at the threshold, rejects without calling the dependency, moves to half-open after the window, closes after the success threshold, reopens on a failed trial, and that a success resets the failure count.

## 📚 Related Patterns

- **State**: the breaker is a state machine, and this is a focused use of that pattern
- **Retry**: retries handle a blip; a breaker handles a dependency that is down
- **Proxy**: a breaker is usually applied as a proxy around the client
