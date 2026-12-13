# Prototype Pattern

## 📖 Overview

The Prototype Pattern creates new objects by copying a fully configured instance instead of building one from scratch. It is the pattern you reach for when construction is expensive, when the configuration is the point, or when the client should not need to know the concrete class it is cloning.

## 🎯 Intent

- Copy an existing object rather than re-running a costly construction
- Keep a catalogue of pre-configured templates and hand out copies
- Guarantee that editing a copy never edits the original

## 🏗️ Structure

```
Prototype<T> (interface)
└── DocumentTemplate  ──copy()──▶ DocumentTemplate
        ├── List<Section>   (deep copied)
        └── Map<String,String> metadata (deep copied)

TemplateRegistry
├── register(DocumentTemplate)
└── create(String name) ──▶ copy of the stored prototype
```

## 🔧 Components

### 1. Prototype interface (`Prototype<T>`)
- One method: `T copy()`
- Documents the contract that the copy must be independent, not a shallow alias

### 2. Concrete prototype (`DocumentTemplate`)
- Holds a name, a list of `Section` objects, and a metadata map
- `copy()` recreates the list, copies each `Section` individually, and copies the map
- Nested objects have their own `copy()`, so deep copying stays local to each class

### 3. Registry (`TemplateRegistry`)
- Stores prototypes by name
- `create(name)` returns `prototype.copy()`, never the stored instance
- Unknown names fail loudly instead of returning `null`

## 💡 Key Features

- **Deep copy, not shallow**: `january.getSection(0) != invoice.getSection(0)`
- **Registry pattern**: clients ask for "Invoice", not for `new DocumentTemplate(...)` with ten lines of setup
- **Catalogue safety**: the registry's own templates can never be mutated by a client
- **Cheap variants**: the expensive setup happens once, and each copy starts from it

## 🚀 Usage Example

```java
DocumentTemplate invoice = new DocumentTemplate("Invoice")
        .addSection("Header", "ACME Corp - Invoice")
        .addSection("Total", "Amount due: 0.00");
invoice.putMetadata("tax", "GST 18%");

TemplateRegistry registry = new TemplateRegistry();
registry.register(invoice);

// Each call returns an independent copy
DocumentTemplate january = registry.create("Invoice");
january.getSection(1).setContent("Amount due: 12,500.00");
january.putMetadata("customer", "Northwind");
```

## ✅ Advantages

1. **Avoids expensive construction**: clone a warmed-up object instead of rebuilding it
2. **Hides concrete classes**: clients work through the prototype interface
3. **Configuration as a first-class object**: templates live in a registry, not in code
4. **Fewer subclasses**: variants are copies with edits, not new classes

## ❌ Disadvantages

1. **Deep copy is easy to get wrong**: a missed nested object silently shares state
2. **Circular references** need extra care when copying
3. **Cloning constructors are not enforced** by the language, so the contract is by convention

## 🎭 Real-World Applications

- Document, email, and report templates
- Game entity spawning (copy a configured enemy)
- Test fixtures and builders that start from a known-good object
- Graph or scene duplication in editors
- `Object.clone()` and copy constructors in the JDK

## 🧪 Testing

```bash
mvn test -Dtest="*Prototype*"
./run-demo.sh prototype
```

The tests prove the copy is a different instance, that nested sections and metadata are deep copied, and that the registry never hands out its stored prototype.

## 📚 Related Patterns

- **Builder**: constructs one object step by step; Prototype copies a finished one
- **Abstract Factory**: can be implemented with a set of prototypes
- **Memento**: stores state to restore later; Prototype creates a new object from state
