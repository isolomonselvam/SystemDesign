# Facade Pattern

## 📖 Overview

The Facade Pattern gives a complex subsystem one simple entry point. The client makes a single call, and the facade decides which subsystems to talk to, in which order, and what to undo when a step fails.

## 🎯 Problem Solved

Placing an order means reserving stock, charging a card, booking a courier, and notifying the customer. That is four services, four failure modes, and a rollback story if the third one breaks. Every client that places an order would otherwise repeat that orchestration and get the rollback wrong.

## 🏗️ Structure

```
                    OrderFacade
                        │
    ┌───────────┬───────┴───────┬──────────────────┐
    │           │               │                  │
Inventory   Payment         Shipping         Notification
Service     Service         Service          Service
```

## 🔧 Components

### 1. Facade (`OrderFacade`)
- `placeOrder(OrderRequest)` runs the whole flow and returns one `OrderResult`
- Owns the compensation logic: release stock when payment fails, refund and release when shipping fails

### 2. Subsystems
- `InventoryService`: stock levels, `reserve`, `release`
- `PaymentService`: `charge`, `refund`, and a ledger of what is on the books
- `ShippingService`: `schedule` returns a tracking number, throws when the courier is down
- `NotificationService`: records the confirmation it would send

### 3. Data classes
- `OrderRequest`: customer, SKU, quantity, amount
- `OrderResult`: success flag, message, tracking number

## 💡 Key Features

- **One call, four services**: the client never sees the subsystem APIs
- **Correct rollback**: a declined card releases stock, a courier outage refunds the charge
- **No partial orders**: a failed order leaves stock, the ledger, and the shipment list exactly as they were
- **Testable**: each subsystem is a plain object, so the failure paths can be triggered without a network

## 🚀 Usage Example

```java
OrderFacade facade = new OrderFacade(inventory, payments, shipping, notifications);

OrderResult result = facade.placeOrder(new OrderRequest("alice", "BOOK-1", 2, 49.98));
if (!result.isSuccess()) {
    System.out.println(result.getMessage());
}
```

## ✅ Advantages

1. **Simpler client code**: one method instead of four coordinated calls
2. **Single place for orchestration and rollback**: correctness lives in one class
3. **Loose coupling**: clients do not compile against the subsystem classes
4. **Easier to swap internals**: the subsystem wiring changes behind the facade

## ❌ Disadvantages

1. **A facade can become a god object** if it keeps absorbing responsibilities
2. **It can hide capability**: clients that need a subsystem detail still have to reach past it
3. **An extra layer** for a flow that only ever has two steps

## 🎭 Real-World Applications

- Checkout flows that span cart, payment, inventory, and email
- Application startup: config, database pool, cache, metrics
- Media transcoding pipelines
- `javax.faces.context.FacesContext` and most framework "service" entry points

## 🧪 Testing

```bash
mvn test -Dtest="*OrderFacade*"
./run-demo.sh facade
```

The tests cover the happy path and each failure path, and assert that stock, charges, shipments, and notifications are all rolled back correctly.

## 📚 Related Patterns

- **Adapter**: changes an interface; a facade simplifies a set of them
- **Mediator**: coordinates peers that talk back; a facade is one-way from the client
- **Proxy**: same interface as its subject; a facade usually defines a new, simpler one
