# Composite Design Pattern in Java

## Definition

The **Composite** pattern is a structural design pattern that lets you compose objects into **tree structures** and then treat **individual objects and groups of objects uniformly**.

-  basically, it lets you treat individual objects and groups of objects uniformly.

The client calls the same method on a single object or on a whole tree, without checking which one it is.

## Real-Life Example

**A company hierarchy.** A manager has a team. The team may contain developers and other managers, who have their own teams. If the CEO asks "show me everyone", the request flows down the whole tree.

Other everyday examples are:
- **File system:** a folder can contain files and other folders.
- **Shopping bundle:** a combo pack can contain single items and other combo packs.

## The Problem Without the Composite Pattern

Without a common type, the client must tell individuals and groups apart:

```java
for (Object obj : company) {
    if (obj instanceof Developer) {
        ((Developer) obj).showDetails();
    } else if (obj instanceof Manager) {
        Manager m = (Manager) obj;
        m.showDetails();
        for (Object child : m.getTeam()) {
            // and again for each child, which might be another Manager...
        }
    }
}
```

- The client is full of `instanceof` checks.
- Handling nested levels needs manual recursion in client code.
- Adding a new kind of employee means changing every place that loops over the tree.

## How the Composite Pattern Solves It

Both `Developer` and `Manager` implement the same interface, `Employee`. A `Manager` holds a list of `Employee` and forwards the call to each child:

```java
public void showDetails() {
    System.out.println("+ Manager name : " + name);
    for (Employee emp : employees) {
        emp.showDetails();      // works for Developer or Manager
    }
}
```

The client just calls `employee.showDetails()`.

## Main Participants

| Role | Class | Responsibility |
|---|---|---|
| **Component** | `Employee` | Common interface for leaves and composites |
| **Leaf** | `Developer` | End object with no children. Does the actual work |
| **Composite** | `Manager` | Stores child `Employee` objects and delegates operations to them |
| **Client** | `Main` | Works with all objects through the `Employee` interface |

## Class Diagram

```mermaid
classDiagram
    class Employee {
        <<interface>>
        +showDetails()
    }
    class Developer {
        -String name
        +showDetails()
    }
    class Manager {
        -String name
        -List~Employee~ employees
        +addEmployees(Employee)
        +removeEmployees(Employee)
        +showDetails()
    }
    Employee <|.. Developer
    Employee <|.. Manager
    Manager o--> "0..*" Employee : children
```

## Can a Composite Contain Another Composite?

**Yes. That is the core of the pattern.** A `Manager` can hold developers and other managers, which gives a tree of any depth. Your `Main` does this:

```
Basant (Manager)
├── Shubham (Developer)
├── Tapan (Manager)
│   ├── Gyan (Developer)
│   └── Saptak (Developer)
└── Manish (Manager)
    ├── Darshan (Developer)
    └── Vandan (Developer)
```

Calling `showDetails()` on Basant visits the whole tree through recursion.

Because composites can hold composites, **cycles must be prevented**. If `manager1` contains `manager2` and `manager2` contains `manager1`, `showDetails()` would recurse until it throws `StackOverflowError`. Your `addEmployees()` guards against this with `createsCycle()`, which rejects adding a manager to itself or anywhere in its own subtree.

## Why `List<Employee>` and Not `List<Developer>`?

- **A manager can manage managers.** `List<Developer>` would not accept a `Manager`, so nesting would be impossible.
- **Program to the interface.** `Manager` only needs to know that each child can `showDetails()`, not what kind of object it is.
- **Uniformity is the point of the pattern.** Using `Employee` is what lets leaves and composites be treated the same.
- **Extensible.** A new type such as `Intern` or `Director` that implements `Employee` works without changing `Manager`.

## Types of Composite Pattern

The difference is where the child-management methods (`add`, `remove`) are declared.

### 1. Safe Composite (used in this project)

Only `Manager` has `addEmployees()` and `removeEmployees()`. The `Employee` interface contains only `showDetails()`.

```java
public interface Employee {
    void showDetails();
}

public class Manager implements Employee {
    public void addEmployees(Employee e) { ... }
    public void removeEmployees(Employee e) { ... }
}
```

### 2. Transparent Composite

`add` and `remove` are declared in the `Component` interface, so leaves must implement them too, usually by throwing an exception.

```java
public interface Employee {
    void showDetails();
    void add(Employee e);
    void remove(Employee e);
}

public class Developer implements Employee {
    public void add(Employee e) {
        throw new UnsupportedOperationException("Developer is a leaf");
    }
    ...
}
```

### Comparison

| Point | Safe | Transparent |
|---|---|---|
| Where child methods live | Composite only | Component interface |
| Type safety | Compile-time. You cannot call `add()` on a leaf | Runtime. A leaf throws an exception |
| Uniformity | Client must cast to the composite to add children | Client can call `add()` on any component |
| Leaf classes | Clean | Carry unused methods |
| Interface Segregation Principle | Respected | Violated |

### Which Is Preferred, and When?

- **Safe composite is the better default in Java.** It is type-safe, leaves stay simple, and mistakes are caught by the compiler. It is the right choice when the client builds the tree once, as in your example, and then only calls operations like `showDetails()`.
- **Transparent composite is preferred when the client must build and modify the tree without knowing the node types.** This is common in UI toolkits and generic tree-handling code. The original GoF book favors transparency, and you accept runtime exceptions in return.

## Spring Boot Use Case: Product Bundles in a Shopping Cart

An e-commerce app sells single products and **bundles**, and a bundle can contain products and other bundles. Pricing a cart should not depend on which is which.

```java
public interface CartItem {
    String getName();
    BigDecimal getPrice();
}

// Leaf
public class Product implements CartItem {
    private final String name;
    private final BigDecimal price;

    public Product(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
}

// Composite
public class Bundle implements CartItem {
    private final String name;
    private final List<CartItem> items = new ArrayList<>();

    public Bundle(String name) { this.name = name; }

    public void add(CartItem item) { items.add(item); }

    public String getName() { return name; }

    public BigDecimal getPrice() {
        return items.stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

@Service
public class CartService {
    public BigDecimal total(List<CartItem> cart) {
        return cart.stream()
                .map(CartItem::getPrice)      // no instanceof checks
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/total")
    public BigDecimal total() {
        // in a real app the cart would be loaded from the database or session
        Bundle gamingKit = new Bundle("Gaming Kit");
        gamingKit.add(new Product("Mouse", new BigDecimal("1200")));
        gamingKit.add(new Product("Keyboard", new BigDecimal("2500")));

        Bundle combo = new Bundle("Mega Combo");
        combo.add(gamingKit);                                           // bundle inside bundle
        combo.add(new Product("Headset", new BigDecimal("3000")));

        return cartService.total(List.of(combo, new Product("Mousepad", new BigDecimal("500"))));
    }
}
```

`CartService` has no idea whether it receives a product or a deeply nested bundle.

**Other places this fits in Spring applications:**
- **Menus and categories:** nested categories, each with sub-categories and products, often stored with a self-referencing `parent_id`.
- **Roles and permissions:** a role group containing roles and other groups.
- **Organization charts:** departments containing teams and employees.
- **Validation or discount rules:** a composite rule that runs a list of child rules.

**Examples inside the Spring Framework itself:** `CompositeFilter` combines several servlet filters into one. `CompositeCacheManager` combines several cache managers. `CompositePropertySource` combines several property sources.

## Project Structure

```
com/sm/dp/structural/composite/
├── Employee.java       (Component)
├── Developer.java      (Leaf)
├── Manager.java        (Composite)
└── Main.java           (Client)
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/structural/composite/*.java
java -cp out com.sm.dp.structural.composite.Main
```

## Sample Output

```
+ Manager name : Tapan
Developer name : Gyan
Developer name : Saptak
------------------
+ Manager name : Basant
Developer name : Shubham
+ Manager name : Tapan
Developer name : Gyan
Developer name : Saptak
------------------
+ Manager name : Basant
Developer name : Shubham
+ Manager name : Tapan
Developer name : Gyan
Developer name : Saptak
+ Manager name : Manish
Developer name : Darshan
Developer name : Vandan
```

## Advantages

- **Uniform treatment:** the client code is simple because it needs no type checks.
- **Handles any depth** of nesting through recursion.
- **Open/Closed Principle:** new component types can be added without changing existing code.
- **Matches natural hierarchies** like organizations, menus and file systems.

## Disadvantages

- **Overly general design.** It can be hard to restrict a composite to certain child types, for example "a team may contain only developers". This needs runtime checks.
- **Cycles must be prevented** manually, as `createsCycle()` does here.
- **Very deep trees** can cause `StackOverflowError`, because operations are recursive.
- **Transparent variant** gives leaves methods that do not make sense for them.

## When to Use

- The data is naturally a **part-whole tree**.
- You want clients to treat single objects and groups **in the same way**.
- Operations need to run over the entire hierarchy, such as total cost, display, search or permission checks.

## Composite vs. Similar Patterns

| Pattern | Difference |
|---|---|
| Composite | Many children, forms a tree, and the operation is applied to all of them |
| Decorator | Wraps exactly one object to add behavior. It is not a tree of many children |
| Iterator | Traverses a structure. It is often used together with Composite |
