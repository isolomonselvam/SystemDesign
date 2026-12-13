# Quick Start Guide

## 🚀 Initial Setup

### Prerequisites Installation

1. **Run the setup script (macOS, uses Homebrew):**
   ```bash
   ./setup.sh
   ```

2. **Restart your terminal** or reload your shell configuration:
   ```bash
   source ~/.zshrc
   ```

3. **Verify installations:**
   ```bash
   java -version
   mvn -version
   ```

### Alternative Manual Installation

The project compiles for **Java 21**, which is what the Maven compiler is configured for.

1. **Install Homebrew** (if not already installed):
   ```bash
   /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
   ```

2. **Install Java 21:**
   ```bash
   brew install openjdk@21
   ```

3. **Install Maven:**
   ```bash
   brew install maven
   ```

4. **Set environment variables** (add to `~/.zshrc`):
   ```bash
   export JAVA_HOME="/opt/homebrew/opt/openjdk@21"
   export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"
   ```

On Linux, install any JDK 21 and Maven 3.6+ from your package manager; nothing else is required.

## 🏗️ Building the Project

Once Java and Maven are installed:

1. **Compile the project:**
   ```bash
   mvn clean compile
   ```

2. **Run tests:**
   ```bash
   mvn test
   ```

3. **Package the project:**
   ```bash
   mvn package
   ```

## 🎯 Running Examples

Every pattern has a demo. The runner script lists them all:

```bash
./run-demo.sh            # list every demo
./run-demo.sh singleton  # run one
```

Or run a demo directly with Maven:

```bash
# Creational
mvn exec:java -Dexec.mainClass="com.designpatterns.creational.singleton.SingletonDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.creational.factory.FactoryDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.creational.factory.abstractfactory.AbstractFactoryDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.creational.builder.BuilderDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.creational.prototype.PrototypeDemo"

# Structural
mvn exec:java -Dexec.mainClass="com.designpatterns.structural.adapter.AdapterDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.structural.bridge.BridgeDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.structural.decorator.DecoratorDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.structural.facade.FacadeDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.structural.proxy.ProxyDemo"

# Behavioral
mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.observer.ObserverDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.strategy.StrategyDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.command.CommandDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.state.StateDemo"

# System design
mvn exec:java -Dexec.mainClass="com.designpatterns.system.loadbalancer.LoadBalancerDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.system.circuitbreaker.CircuitBreakerDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.system.ratelimiter.RateLimiterDemo"
mvn exec:java -Dexec.mainClass="com.designpatterns.system.cache.CacheDemo"
```

## 📁 Project Structure Overview

```
SystemDesign/
├── src/
│   ├── main/
│   │   ├── java/com/designpatterns/
│   │   │   ├── creational/
│   │   │   │   ├── singleton/          # ✅ Implemented + tested
│   │   │   │   ├── factory/            # ✅ Implemented + tested
│   │   │   │   │   └── abstractfactory/ # ✅ Implemented + tested
│   │   │   │   ├── builder/            # ✅ Implemented + tested
│   │   │   │   └── prototype/          # ✅ Implemented + tested
│   │   │   ├── structural/
│   │   │   │   ├── adapter/            # ✅ Implemented + tested
│   │   │   │   ├── bridge/             # ✅ Implemented + tested
│   │   │   │   ├── decorator/          # ✅ Implemented + tested
│   │   │   │   ├── facade/             # ✅ Implemented + tested
│   │   │   │   └── proxy/              # ✅ Implemented + tested
│   │   │   ├── behavioral/
│   │   │   │   ├── observer/           # ✅ Implemented + tested
│   │   │   │   ├── strategy/           # ✅ Implemented + tested
│   │   │   │   ├── command/            # ✅ Implemented + tested
│   │   │   │   └── state/              # ✅ Implemented + tested
│   │   │   └── system/
│   │   │       ├── loadbalancer/       # ✅ Implemented + tested
│   │   │       ├── circuitbreaker/     # ✅ Implemented + tested
│   │   │       ├── ratelimiter/        # ✅ Implemented + tested
│   │   │       └── cache/              # ✅ Implemented + tested
│   │   └── resources/
│   │       └── logback.xml             # ✅ Logging configuration
│   └── test/
│       └── java/com/designpatterns/    # ✅ One test class per pattern
├── pom.xml                             # ✅ Maven configuration
├── README.md                           # ✅ Comprehensive documentation
├── run-demo.sh                         # ✅ Demo runner for every pattern
├── setup.sh                            # ✅ Automated setup script
├── LICENSE                             # ✅ MIT
└── .gitignore                          # ✅ Git ignore rules
```

## 🧪 Testing

### Run all tests:
```bash
mvn test
```

19 test classes, 205 tests, no network calls and no sleeps in the timing-sensitive tests.

### Run specific pattern tests:
```bash
mvn test -Dtest="*Singleton*"
mvn test -Dtest="*Factory*"
mvn test -Dtest="*CircuitBreaker*"
```

### Where the reports are:
```
target/surefire-reports/
```

## 📚 Next Steps

1. **Explore existing patterns:**
   - Creational: `src/main/java/com/designpatterns/creational/`
   - Structural: `src/main/java/com/designpatterns/structural/`
   - Behavioral: `src/main/java/com/designpatterns/behavioral/`
   - System design: `src/main/java/com/designpatterns/system/`

2. **Add new patterns:**
   - Use the existing structure as a template
   - Each pattern should have: implementation classes, a demo class, a package README, and unit tests

3. **Extend current patterns:**
   - Add more shape types to the Factory pattern
   - Implement different Singleton variations (Enum-based, Bill Pugh, etc.)
   - Add a sliding-window rate limiter next to the token bucket and fixed window

## 🔧 Development Tips

- **IDE Setup:** Import as a Maven project in your preferred IDE
- **Code Style:** Follow Java naming conventions and add comprehensive JavaDoc
- **Testing:** Write unit tests for all new patterns; use an injected `Clock` for anything time-based
- **Logging:** Use SLF4J for logging (already configured)

## 🐛 Troubleshooting

### Common Issues:

1. **Java not found:**
   - Ensure JAVA_HOME is set correctly
   - Restart terminal after installation

2. **Maven not found:**
   - Check if Maven is in your PATH
   - Reinstall using Homebrew

3. **Compilation errors:**
   - Ensure you're using Java 21+ (the compiler target is 21)
   - Check for missing dependencies in pom.xml

### Getting Help:

- Check the main README.md for detailed documentation
- Each pattern package has its own README.md
- Review existing implementations for patterns

Happy coding! 🚀
