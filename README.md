# System Design Patterns in Java

A practical Java project demonstrating the design patterns that show up most in real systems, from the classic Gang of Four creational and structural patterns to the system-level building blocks (load balancing, circuit breaking, rate limiting, caching) that keep a service standing.

Every pattern in this repository has working code, unit tests that prove the behaviour, and a runnable demo. Nothing is listed here that is not implemented.

## 📋 Table of Contents

- [Overview](#overview)
- [Project Structure](#project-structure)
- [Design Patterns Included](#design-patterns-included)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Running Demos](#running-demos)
- [Running Tests](#running-tests)
- [Pattern Examples](#pattern-examples)
- [Contributing](#contributing)

## 🎯 Overview

This project serves as a practical reference for implementing design patterns in Java. Each pattern is implemented with:
- Clear, well-documented code with JavaDoc on the parts that matter
- A unit test suite that proves the behaviour, not just the happy path
- A runnable demo (`main` class) that shows the pattern at work
- A package README explaining what the pattern is, when to use it, and what the implementation actually does

18 patterns, 19 test classes, 205 tests, no external services and no paid dependencies: everything runs locally from a clone.

## 📁 Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── designpatterns/
│   │           ├── creational/          # Creational patterns
│   │           │   ├── singleton/       ✅ Implemented + tested
│   │           │   ├── factory/         ✅ Implemented + tested
│   │           │   │   └── abstractfactory/  ✅ Implemented + tested
│   │           │   ├── builder/         ✅ Implemented + tested
│   │           │   └── prototype/       ✅ Implemented + tested
│   │           ├── structural/          # Structural patterns
│   │           │   ├── adapter/         ✅ Implemented + tested
│   │           │   ├── bridge/          ✅ Implemented + tested
│   │           │   ├── decorator/       ✅ Implemented + tested
│   │           │   ├── facade/          ✅ Implemented + tested
│   │           │   └── proxy/           ✅ Implemented + tested
│   │           ├── behavioral/          # Behavioral patterns
│   │           │   ├── observer/        ✅ Implemented + tested
│   │           │   ├── strategy/        ✅ Implemented + tested
│   │           │   ├── command/         ✅ Implemented + tested
│   │           │   └── state/           ✅ Implemented + tested
│   │           └── system/              # System design patterns
│   │               ├── loadbalancer/    ✅ Implemented + tested
│   │               ├── circuitbreaker/  ✅ Implemented + tested
│   │               ├── ratelimiter/     ✅ Implemented + tested
│   │               └── cache/           ✅ Implemented + tested
│   └── resources/
│       └── logback.xml
└── test/
    └── java/
        └── com/
            └── designpatterns/          # One test class per pattern (the adapter has two)
```

## 🎨 Design Patterns Included

### Creational Patterns
- **✅ Singleton**: Ensures a class has only one instance with thread-safe implementation
- **✅ Factory Method**: Creates objects without specifying exact classes (Shape factory example)
- **✅ Abstract Factory**: Creates families of related objects (Windows/Mac UI component families)
- **✅ Builder**: Constructs an immutable complex object step by step (HTTP request builder)
- **✅ Prototype**: Creates objects by cloning existing instances (document template registry)

### Structural Patterns
- **✅ Adapter**: Allows incompatible interfaces to work together (Media player example)
- **✅ Bridge**: Separates an abstraction from its implementation so both vary independently (remotes and devices)
- **✅ Decorator**: Adds behavior to objects dynamically (Coffee shop example)
- **✅ Facade**: Provides a simplified interface to complex subsystems (order placement across four services)
- **✅ Proxy**: Provides a placeholder/surrogate for another object (lazy + caching proxy, protection proxy)

### Behavioral Patterns
- **✅ Observer**: Defines a one-to-many dependency between objects (News subscription example)
- **✅ Strategy**: Defines a family of algorithms and makes them interchangeable (Payment processing example)
- **✅ Command**: Encapsulates a request as an object (undo/redo text editor)
- **✅ State**: Allows an object to alter its behavior when its internal state changes (order lifecycle)

### System Design Patterns
- **✅ Load Balancer**: Distributes incoming requests across multiple servers (round robin, least connections, weighted)
- **✅ Circuit Breaker**: Prevents cascading failures in distributed systems (closed/open/half-open with an injected clock)
- **✅ Rate Limiter**: Controls the rate of requests to prevent system overload (token bucket, fixed window)
- **✅ Cache**: Stores frequently accessed data for quick retrieval (bounded LRU with TTL and hit/miss stats)

## 🔧 Prerequisites

- Java 21 or higher (the Maven compiler is configured for 21)
- Maven 3.6 or higher
- IDE of your choice (IntelliJ IDEA, Eclipse, VS Code)

## 🚀 Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/isolomonselvam/SystemDesign.git
   cd SystemDesign
   ```

2. **Build the project**
   ```bash
   mvn clean compile
   ```

3. **Run the tests**
   ```bash
   mvn test
   ```

4. **Run a specific pattern example**
   ```bash
   mvn exec:java -Dexec.mainClass="com.designpatterns.creational.singleton.SingletonDemo"
   ```

## 🎭 Running Demos

Use the convenient demo runner script to explore any pattern:

```bash
# Show available demos
./run-demo.sh

# Run a specific demo
./run-demo.sh singleton
./run-demo.sh builder
./run-demo.sh circuitbreaker
```

| Demo | Command | What it shows |
|---|---|---|
| Singleton | `./run-demo.sh singleton` | One instance across threads |
| Factory Method | `./run-demo.sh factory` | Shape creation with validation |
| Abstract Factory | `./run-demo.sh abstractfactory` | Windows and Mac component families |
| Builder | `./run-demo.sh builder` | Step-by-step request building and build-time validation |
| Prototype | `./run-demo.sh prototype` | A registry handing out independent copies |
| Adapter | `./run-demo.sh adapter` | MP3 native, MP4/VLC through an adapter |
| Bridge | `./run-demo.sh bridge` | Any remote driving any device |
| Decorator | `./run-demo.sh decorator` | Coffee with stacked decorators |
| Facade | `./run-demo.sh facade` | One call, four subsystems, correct rollback |
| Proxy | `./run-demo.sh proxy` | Lazy loading, cache hits, refused access |
| Observer | `./run-demo.sh observer` | Publish/subscribe with unsubscribe |
| Strategy | `./run-demo.sh strategy` | Swapping payment strategies at runtime |
| Command | `./run-demo.sh command` | Undo and redo over a text editor |
| State | `./run-demo.sh state` | Order lifecycle with illegal transitions refused |
| Load Balancer | `./run-demo.sh loadbalancer` | Round robin, least connections, weighting |
| Circuit Breaker | `./run-demo.sh circuitbreaker` | Opening, fast failing, and recovering |
| Rate Limiter | `./run-demo.sh ratelimiter` | Burst absorbed, then throttled |
| Cache | `./run-demo.sh cache` | LRU eviction, read-through, TTL expiry |

Or run any demo directly with Maven:
```bash
mvn exec:java -Dexec.mainClass="com.designpatterns.system.circuitbreaker.CircuitBreakerDemo"
```

## 🧪 Running Tests

Run all tests (19 test classes, 205 tests):
```bash
mvn test
```

Run the tests for one pattern:
```bash
mvn test -Dtest="*Singleton*"
mvn test -Dtest="*Strategy*"
mvn test -Dtest="*Observer*"
mvn test -Dtest="*Decorator*"
mvn test -Dtest="*Adapter*"
mvn test -Dtest="*Bridge*"
mvn test -Dtest="*Facade*"
mvn test -Dtest="*Proxy*"
mvn test -Dtest="*Builder*"
mvn test -Dtest="*Prototype*"
mvn test -Dtest="*Command*"
mvn test -Dtest="*State*"
mvn test -Dtest="*LoadBalancer*"
mvn test -Dtest="*CircuitBreaker*"
mvn test -Dtest="*RateLimiter*"
mvn test -Dtest="*LruCache*"
```

Surefire writes an HTML and text report per class to `target/surefire-reports/`.

Time-dependent patterns (circuit breaker, rate limiter, cache TTL) take a `java.time.Clock`. Their tests advance a hand-moved clock instead of sleeping, so those tests are fast and never flaky.

## 📚 Pattern Examples

### Singleton Pattern
- Thread-safe implementation using double-checked locking
- Clone prevention, and a guard that refuses a second construction through the private constructor once an instance exists
- Business logic demonstration

### Factory Method Pattern
- Shape creation factory with Circle, Rectangle and Triangle
- Type-safe enum-based factory method with parameter validation
- Heron's formula for triangle area, plus triangle type and perimeter helpers

### Abstract Factory Pattern
- `UIFactory` abstract factory with `WindowsUIFactory` and `MacUIFactory`
- Three related products per family: `Button`, `TextField`, `Checkbox`
- The guarantee under test: one factory never mixes styles, and families swap as a unit

### Builder Pattern
- `HttpRequest` is immutable, with a fluent `HttpRequest.Builder`
- Defaults for optional values, one required value (URL), and all validation in `build()`
- `toBuilder()` derives a variant without touching the original

### Prototype Pattern
- `DocumentTemplate` copies itself deeply: sections, each `Section`, and the metadata map
- `TemplateRegistry` keeps prototypes and hands out copies, never the stored instance
- Tests prove that editing a copy never edits the template or another copy

### Adapter Pattern
- **MediaPlayer** interface as the target interface that clients expect
- **AdvancedMediaPlayer** interface as the adaptee interface with a generic `play()` method
- **Mp4Player**, **VlcPlayer** as concrete adaptees that implement specific media formats
- **MediaAdapter** that bridges the gap between MediaPlayer and AdvancedMediaPlayer interfaces
- **AudioPlayer** as client that natively supports MP3 and uses adapters for other formats

**Key Features:**
- ✅ **SOLID Compliance**: Uses generic `play()` method instead of format-specific methods
- ✅ **Open/Closed Principle**: New formats can be added without modifying existing interfaces
- ✅ **Clean Architecture**: Simple, focused implementation without over-engineering
- ✅ **Real-world Scenario**: Media player with format compatibility through adapters

### Bridge Pattern
- `RemoteControl` abstraction with `BasicRemote` and `AdvancedRemote` refinements
- `Device` implementation interface with `TV` and `Radio`
- Any remote drives any device, and device-specific features (channel, frequency) stay on the device
- `AdvancedRemote` adds mute with volume restore and a one-call quick setup

### Decorator Pattern
- **Coffee** interface as the component
- **SimpleCoffee** (and **SimpleTea**) as concrete components
- **CoffeeDecorator** as the base decorator
- **MilkDecorator**, **SugarDecorator**, **WhipDecorator** as concrete decorators
- Dynamic behavior addition without altering structure

### Facade Pattern
- `OrderFacade` hides four subsystems: inventory, payment, shipping, notification
- One `placeOrder()` call returns one result
- Correct compensation: a declined card releases stock, a courier outage refunds the charge and releases stock

### Proxy Pattern
- `DataSource` subject with a `RealDataSource` that counts how often it is hit
- `CachingDataSourceProxy`: lazy creation plus caching, with hit and miss counters
- `AccessControlledDataSource`: a protection proxy that refuses a non-admin call before it reaches the target

### Observer Pattern
- **Observer** interface for receiving notifications
- **Subject** interface for managing observers
- **NewsAgency** as concrete subject that publishes news
- **NewsSubscriber** as concrete observer that receives news
- Simple subscription/unsubscription mechanism

### Strategy Pattern
- **PaymentStrategy** interface defining the contract
- **CreditCardPayment**, **PayPalPayment**, **BankTransferPayment** concrete strategies
- **PaymentContext** that uses strategies interchangeably
- Comprehensive validation and error handling
- Real-world payment processing simulation

### Command Pattern
- `Command` with `execute()`, `undo()` and a description
- `InsertTextCommand` and `DeleteTextCommand` over a `TextEditor` receiver
- `CommandInvoker` keeps undo and redo stacks and clears redo when a new command runs
- Delete captures the removed text, so undo restores the exact characters

### State Pattern
- `OrderState` with five states: `NEW`, `PAID`, `SHIPPED`, `DELIVERED`, `CANCELLED`
- Each state allows only the transitions that make sense and throws otherwise
- Cancelling from `PAID` refunds; cancelling after shipping is refused
- The order keeps a history of every transition

### Load Balancer
- One `LoadBalancer` interface with three strategies: round robin, least connections, smooth weighted round robin
- Health checks take a server out of rotation and return it when it recovers
- `select()` accounts for the connection, so least-connections sees real load
- An empty pool throws `NoAvailableServerException` instead of returning a dead server

### Circuit Breaker
- Three states: `CLOSED`, `OPEN`, `HALF_OPEN`, with configurable failure and success thresholds
- While open, calls are rejected without touching the dependency
- After the open window, trial calls decide: enough successes close the circuit, one failure reopens it
- Time comes from an injected `Clock`, so the policy is testable without sleeping

### Rate Limiter
- `TokenBucketRateLimiter`: capacity plus refill interval, allows a burst and enforces a steady rate
- `FixedWindowRateLimiter`: max requests per window, with the boundary-burst trade-off documented
- Both are thread safe and take an injected `Clock`
- Rejected counts and available permits are readable

### Cache
- `LruCache` built on a `LinkedHashMap` in access order, so a read protects an entry from eviction
- Optional TTL, stamped on each entry when it is written, evaluated against an injected `Clock`
- `getOrLoad` provides read-through caching
- `CacheStats` reports hits, misses, evictions, expirations and the hit ratio

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/new-pattern`)
3. Commit your changes (`git commit -am 'Add new pattern'`)
4. Push to the branch (`git push origin feature/new-pattern`)
5. Create a Pull Request

Each new pattern should follow the existing layout: a package under the right category, a `XxxDemo` class with a `main`, a package `README.md`, and a test class that proves the behaviour.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🎯 Next Steps

After setup, you can:
1. Explore existing patterns in the `src/main/java/com/designpatterns/` directory
2. Run the demo for any pattern with `./run-demo.sh`
3. Add your own pattern implementations
4. Write tests for new patterns
5. Extend existing patterns with new features

Happy coding! 🚀
