#!/bin/bash

echo "🎯 Design Patterns Demo Runner"
echo "================================"

if [ $# -eq 0 ]; then
    echo "Available demos:"
    echo "  singleton       - Run Singleton Pattern Demo"
    echo "  factory         - Run Factory Pattern Demo"
    echo "  abstractfactory - Run Abstract Factory Pattern Demo"
    echo "  builder         - Run Builder Pattern Demo"
    echo "  prototype       - Run Prototype Pattern Demo"
    echo "  adapter         - Run Adapter Pattern Demo"
    echo "  bridge          - Run Bridge Pattern Demo"
    echo "  decorator       - Run Decorator Pattern Demo"
    echo "  facade          - Run Facade Pattern Demo"
    echo "  proxy           - Run Proxy Pattern Demo"
    echo "  observer        - Run Observer Pattern Demo"
    echo "  strategy        - Run Strategy Pattern Demo"
    echo "  command         - Run Command Pattern Demo"
    echo "  state           - Run State Pattern Demo"
    echo "  loadbalancer    - Run Load Balancer Demo"
    echo "  circuitbreaker  - Run Circuit Breaker Demo"
    echo "  ratelimiter     - Run Rate Limiter Demo"
    echo "  cache           - Run Cache Demo"
    echo ""
    echo "Usage: $0 <pattern-name>"
    echo "Example: $0 singleton"
    exit 1
fi

PATTERN=$1

case $PATTERN in
    "singleton")
        echo "🔧 Running Singleton Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.creational.singleton.SingletonDemo" -q
        ;;
    "factory")
        echo "🏭 Running Factory Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.creational.factory.FactoryDemo" -q
        ;;
    "abstractfactory")
        echo "🏭 Running Abstract Factory Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.creational.factory.abstractfactory.AbstractFactoryDemo" -q
        ;;
    "builder")
        echo "🧱 Running Builder Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.creational.builder.BuilderDemo" -q
        ;;
    "prototype")
        echo "📄 Running Prototype Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.creational.prototype.PrototypeDemo" -q
        ;;
    "adapter")
        echo "🔌 Running Adapter Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.structural.adapter.AdapterDemo" -q
        ;;
    "bridge")
        echo "🌉 Running Bridge Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.structural.bridge.BridgeDemo" -q
        ;;
    "decorator")
        echo "☕ Running Decorator Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.structural.decorator.DecoratorDemo" -q
        ;;
    "facade")
        echo "🏪 Running Facade Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.structural.facade.FacadeDemo" -q
        ;;
    "proxy")
        echo "🛡️  Running Proxy Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.structural.proxy.ProxyDemo" -q
        ;;
    "observer")
        echo "📰 Running Observer Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.observer.ObserverDemo" -q
        ;;
    "strategy")
        echo "💳 Running Strategy Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.strategy.StrategyDemo" -q
        ;;
    "command")
        echo "⌨️  Running Command Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.command.CommandDemo" -q
        ;;
    "state")
        echo "🚚 Running State Pattern Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.behavioral.state.StateDemo" -q
        ;;
    "loadbalancer")
        echo "⚖️  Running Load Balancer Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.system.loadbalancer.LoadBalancerDemo" -q
        ;;
    "circuitbreaker")
        echo "🔌 Running Circuit Breaker Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.system.circuitbreaker.CircuitBreakerDemo" -q
        ;;
    "ratelimiter")
        echo "🚦 Running Rate Limiter Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.system.ratelimiter.RateLimiterDemo" -q
        ;;
    "cache")
        echo "🗄️  Running Cache Demo..."
        mvn exec:java -Dexec.mainClass="com.designpatterns.system.cache.CacheDemo" -q
        ;;
    *)
        echo "❌ Unknown pattern: $PATTERN"
        echo "Available patterns: singleton, factory, abstractfactory, builder, prototype, adapter, bridge, decorator, facade, proxy, observer, strategy, command, state, loadbalancer, circuitbreaker, ratelimiter, cache"
        exit 1
        ;;
esac
