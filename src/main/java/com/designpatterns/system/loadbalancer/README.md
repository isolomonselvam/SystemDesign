# Load Balancer

## 📖 Overview

A load balancer spreads incoming requests across a pool of servers so that no single machine takes all the traffic. This package implements three routing strategies behind one interface, with health checks so a failed server stops receiving requests.

## 🎯 Intent

- Distribute traffic evenly across identical backends
- Take an unhealthy server out of rotation without redeploying
- Let the routing strategy change without touching the caller

## 🏗️ Structure

```
LoadBalancer (interface)
└── AbstractLoadBalancer        server pool, health, "nothing available" error
    ├── RoundRobinLoadBalancer
    ├── LeastConnectionsLoadBalancer
    └── WeightedRoundRobinLoadBalancer
```

## 🔧 Components

### 1. `Server`
- An id, a weight, a health flag, and a live count of active connections
- `acquire()` and `release()` maintain that count

### 2. `LoadBalancer` / `AbstractLoadBalancer`
- `addServer`, `removeServer`, `setHealthy`, `select`, `getServers`, `getHealthyServers`
- The abstract base owns the pool and raises `NoAvailableServerException` when nothing can serve

### 3. Strategies
| Strategy | Picks | Good when |
|---|---|---|
| `RoundRobinLoadBalancer` | next healthy server in order | requests cost roughly the same |
| `LeastConnectionsLoadBalancer` | healthy server with fewest active connections | request cost varies a lot |
| `WeightedRoundRobinLoadBalancer` | smooth weighted rotation (nginx algorithm) | servers have different capacity |

## 💡 Key Features

- **Health aware**: an unhealthy server is skipped, and the rotation resumes cleanly when it returns
- **Smooth weighting**: weights 5:1 produce 5:1 traffic without sending five requests to one server in a row
- **Connection accounting**: `select()` marks a connection active, so least-connections sees real load
- **Fails loudly**: with every server down, the balancer throws instead of returning a dead server

## 🚀 Usage Example

```java
LoadBalancer balancer = new RoundRobinLoadBalancer();
balancer.addServer(new Server("app-1"));
balancer.addServer(new Server("app-2"));

Server server = balancer.select();   // app-1
try {
    handle(server);
} finally {
    server.release();                // always give the connection back
}

balancer.setHealthy("app-1", false); // app-1 stops receiving traffic
```

## ✅ Advantages

1. **Interchangeable strategies**: one interface, three policies
2. **Health checks built in**: no traffic to a server that is known to be down
3. **Observable**: connection counts and selection history are easy to assert in tests
4. **No external service**: runs entirely in memory, so it is testable and demo-able offline

## ❌ Disadvantages

1. **Single process**: a real load balancer is shared state across machines, which needs consensus or a shared registry
2. **No session affinity**: none of these strategies keep a client on one server
3. **Health is a flag here**: a production system needs active probes and failure thresholds (see the Circuit Breaker)

## 🎭 Real-World Applications

- nginx, HAProxy, and Envoy upstream balancing
- Client-side balancing in gRPC and service meshes
- Database read-replica routing
- Job queues distributing work to workers

## 🧪 Testing

```bash
mvn test -Dtest="*LoadBalancer*"
./run-demo.sh loadbalancer
```

The tests assert exact distributions for round robin and weighting, that unhealthy servers are skipped, that least-connections follows the live connection count, and that an empty pool throws.

## 📚 Related Patterns

- **Circuit Breaker**: protects a caller from a failing dependency; a load balancer spreads load across healthy ones
- **Strategy**: the pattern this package uses to swap routing algorithms
- **Proxy**: a load balancer is often implemented as a proxy in front of the pool
