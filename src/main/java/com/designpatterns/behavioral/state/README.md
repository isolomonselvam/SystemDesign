# State Pattern

## 📖 Overview

The State Pattern lets an object change its behaviour when its internal state changes. Instead of one method full of `if (status == SHIPPED)` checks, each state becomes a class that decides which actions are legal and what comes next.

## 🎯 Intent

- Make state-dependent behaviour explicit instead of scattered through conditionals
- Keep the legal transitions in one place per state
- Fail loudly when a caller tries something the current state does not allow

## 🏗️ Structure

```
Order (context) ──delegates──▶ OrderState (interface)
                                 ├── NewOrderState
                                 ├── PaidState
                                 ├── ShippedState
                                 ├── DeliveredState
                                 └── CancelledState
```

## 🔧 Components

### 1. Context (`Order`)
- Holds the current state and the order's own data (id, amount, paid, refunded)
- Delegates `pay()`, `ship()`, `deliver()`, `cancel()` to the current state
- Records every transition in a history list

### 2. State interface (`OrderState`)
- One method per action, each taking the context so the state can move it
- `getName()` for display and history

### 3. Concrete states
| State | pay | ship | deliver | cancel |
|---|---|---|---|---|
| `NEW` | → PAID | ✗ | ✗ | → CANCELLED |
| `PAID` | ✗ | → SHIPPED | ✗ | → CANCELLED (refund) |
| `SHIPPED` | ✗ | ✗ | → DELIVERED | ✗ |
| `DELIVERED` | ✗ | ✗ | ✗ | ✗ |
| `CANCELLED` | ✗ | ✗ | ✗ | ✗ |

### 4. Shared base (`BaseOrderState`)
- One helper, `reject(action)`, so every illegal action throws the same message shape

## 💡 Key Features

- **Rules live with the state**: `ShippedState` refuses a cancel, so nothing else has to remember why
- **Refund is tied to the transition**: cancelling from `PAID` refunds; cancelling from `NEW` does not, because nothing was charged
- **Terminal states**: `DELIVERED` and `CANCELLED` reject every action
- **Auditable**: `getHistory()` shows the whole life of the order

## 🚀 Usage Example

```java
Order order = new Order("ORD-1001", 149.99);

order.pay();      // NEW  -> PAID
order.ship();     // PAID -> SHIPPED
order.deliver();  // SHIPPED -> DELIVERED

order.cancel();   // throws IllegalStateException: Cannot cancel an order that is DELIVERED
```

## ✅ Advantages

1. **No sprawling conditionals**: each state is small and readable
2. **Open for extension**: a new state is a new class, not another branch
3. **Illegal transitions are impossible to miss**: they throw with the state name in the message
4. **Testable**: each state can be exercised on its own

## ❌ Disadvantages

1. **More classes**: five states means five classes
2. **Transitions are spread out**: to see the whole machine you read every state (this README's table helps)
3. **Overkill** for a two-state flag

## 🎭 Real-World Applications

- Order, payment, and shipment lifecycles
- TCP connection states
- Media players (playing, paused, stopped)
- Vending machines and ATMs
- Workflow engines and approval chains

## 🧪 Testing

```bash
mvn test -Dtest="*OrderState*"
./run-demo.sh state
```

The tests walk the happy path, every illegal transition from every state, the refund-on-cancel rule, and the history log.

## 📚 Related Patterns

- **Strategy**: same structure, different intent: Strategy swaps algorithms the client chooses, State swaps behaviour as the object's own state changes
- **Command**: can trigger transitions
- **Memento**: captures state for rollback rather than defining behaviour
