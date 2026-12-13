# Command Pattern

## 📖 Overview

The Command Pattern turns a request into an object. Once a request is an object it can be queued, logged, stored in a history, and reversed. This implementation is the classic use: an undo/redo stack over a text editor.

## 🎯 Intent

- Encapsulate a request as an object with everything it needs to run
- Let the invoker trigger actions without knowing what they do
- Support undo, redo, queueing, and logging by storing commands instead of calls

## 🏗️ Structure

```
Command (interface)
├── InsertTextCommand ──▶ TextEditor (receiver)
└── DeleteTextCommand ──▶ TextEditor (receiver)

CommandInvoker
├── undoStack
├── redoStack
└── history
```

## 🔧 Components

### 1. Command (`Command`)
- `execute()`, `undo()`, `getDescription()`
- The description is what makes the history readable

### 2. Concrete commands
- `InsertTextCommand`: inserts text at a position; `undo()` deletes exactly that many characters at that position
- `DeleteTextCommand`: deletes a range and captures the removed text on `execute()`; `undo()` inserts it back at the same position

### 3. Receiver (`TextEditor`)
- Holds the buffer and does the real work: `insert`, `delete`, with bounds checks
- Has no idea commands or undo exist

### 4. Invoker (`CommandInvoker`)
- Runs commands, keeps the undo and redo stacks
- Clears redo whenever a new command is executed, because the old redo branch no longer applies

## 💡 Key Features

- **True undo**: `DeleteTextCommand` stores the deleted text, so undo restores the exact characters, not an approximation
- **Order matters**: undoing twice reverses the last two commands in reverse order
- **Redo**: undone commands are pushed to a redo stack and re-executed
- **Audit trail**: `getHistory()` returns every execute, undo, and redo in order

## 🚀 Usage Example

```java
TextEditor editor = new TextEditor();
CommandInvoker invoker = new CommandInvoker();

invoker.execute(new InsertTextCommand(editor, 0, "Hello"));
invoker.execute(new DeleteTextCommand(editor, 0, 5));

invoker.undo();                 // "Hello" comes back
invoker.undo();                 // buffer is empty
invoker.redo();                 // "Hello" again
```

## ✅ Advantages

1. **Undo/redo for free**: any command that can reverse itself plugs in
2. **Decoupling**: the invoker does not know the receiver or the operation
3. **Composable**: commands can be queued, batched, or replayed from a log
4. **Testable**: a command is a small object with a clear execute/undo pair

## ❌ Disadvantages

1. **One class per operation** adds code for simple actions
2. **Undo is not always possible**: irreversible operations need a different design (compensating actions)
3. **State must be captured**: a command that forgets to store what it changed cannot undo correctly

## 🎭 Real-World Applications

- Text and image editors (undo/redo)
- Transaction scripts and database migration steps
- Job queues and task schedulers
- GUI buttons and menu items bound to actions
- `Runnable` itself is the degenerate form of this pattern

## 🧪 Testing

```bash
mvn test -Dtest="*Command*"
./run-demo.sh command
```

The tests cover insert/delete round trips, undo order across several commands, redo, redo invalidation on a new command, and the empty-stack cases.

## 📚 Related Patterns

- **Memento**: stores state for undo without exposing internals; Command stores the operation
- **Strategy**: swaps algorithms; Command packages a request
- **Observer**: can be used to trigger commands on events
