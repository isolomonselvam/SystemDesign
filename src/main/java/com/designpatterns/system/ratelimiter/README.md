# Rate Limiter

## 📖 Overview

A rate limiter caps how many requests a caller may make in a period. It is what keeps one noisy client from consuming a shared service, and it is the first line of defence against retry storms and abuse.

This package implements two algorithms behind one interface: a token bucket and a fixed window.

## 🎯 Intent

- Bound the request rate a client or a tenant can use
- Allow a short burst while enforcing a steady average
- Reject cheaply and predictably instead of queueing until everything times out

## 🏗️ Structure

```
RateLimiter (interface)
├── TokenBucketRateLimiter   capacity + refill interval
└── FixedWindowRateLimiter   max requests per window
```

## 🔧 Components

### 1. `RateLimiter`
- `tryAcquire()` returns whether the request may proceed
- `getAvailablePermits()` for observability
- `getRejectedCount()` so throttling is measurable

### 2. `TokenBucketRateLimiter`
- A bucket of up to `capacity` tokens; one token per request
- One token is restored every `refillInterval`
- Fractional tokens are kept, so two half-elapsed intervals equal one token
- Bursts up to `capacity` are allowed, then the steady rate takes over

### 3. `FixedWindowRateLimiter`
- Time is split into fixed windows of `window` length
- Each window allows at most `maxRequests`
- The counter resets when the clock crosses into a new window

## 💡 Key Features

- **Injected clock**: both limiters read time from a `Clock`, so the tests move time instead of sleeping
- **Thread safe**: `tryAcquire` is synchronized, so concurrent callers cannot over-admit
- **Honest trade-off**: the fixed window is simpler but allows up to twice the limit across a boundary; that is documented rather than hidden
- **Measurable**: rejected counts and available permits are both readable

## 🚀 Usage Example

```java
RateLimiter limiter = new TokenBucketRateLimiter(10, Duration.ofMillis(100), Clock.systemUTC());

if (limiter.tryAcquire()) {
    handle(request);
} else {
    respondWith(429, "rate limit exceeded");
}
```

## ✅ Advantages

1. **Protects shared capacity**: one client cannot starve the rest
2. **Cheap**: a counter and a timestamp per limiter, no external store
3. **Predictable**: the policy is a few numbers, easy to reason about and to tune
4. **Burst friendly** (token bucket): short spikes are fine as long as the average holds

## ❌ Disadvantages

1. **Per-process**: a fleet needs a shared store (Redis) to enforce a global limit
2. **Fixed window boundary burst**: up to twice the limit across the seam
3. **Rejections need a story**: a 429 without a retry hint is a bad client experience

## 🎭 Real-World Applications

- API gateways and public API quotas
- Login and OTP endpoints (credential stuffing defence)
- Outbound calls to a third-party API with a documented quota
- Queue consumers limiting downstream pressure

## 🧪 Testing

```bash
mvn test -Dtest="*RateLimiter*"
./run-demo.sh ratelimiter
```

The tests prove the initial allowance, the rejection at the limit, refill over time, that the bucket never exceeds capacity, fractional refill, window rollover, and that configuration is validated.

## 📚 Related Patterns

- **Circuit Breaker**: reacts to failures; a rate limiter caps volume before failures happen
- **Load Balancer**: spreads accepted traffic; a rate limiter decides what is accepted
- **Proxy**: both limiters are usually applied in a proxy or filter in front of the service
