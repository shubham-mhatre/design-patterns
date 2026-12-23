# Adapter Design Pattern in Java

## Definition

The **Adapter** pattern is a structural design pattern that lets objects with **incompatible interfaces** work together. An adapter wraps an existing class and translates calls from the interface your code expects into the interface the class actually has.

It is also known as the **Wrapper** pattern.

## Real-Life Example

A laptop charger has a 3-pin plug, but the wall socket in a hotel abroad has 2 holes. A **travel adapter** sits between them. The plug and the socket are not changed. The adapter makes them fit.

In this project:

| Real-world | In code |
|---|---|
| Wall socket (what you need) | `PaymentProcessor` |
| Foreign plug (what you have) | `RazorPay`, `GooglePay` |
| Travel adapter | `RazorPayAdapter`, `GooglePayAdapter` |

## The Problem Without the Adapter Pattern

Our application wants to take payments through one simple interface:

```java
public interface PaymentProcessor {
    int pay(double amount);   // returns 1 for success, 0 for failure
}
```

But the third-party payment libraries each look different, and we cannot change them:

```java
public class RazorPay {
    public String executePayment(double amount) { ... }   // returns "SUCCESS"
}

public class GooglePay {
    public boolean process(double amount) { ... }         // returns true
}
```

The method names and return types are different. Without an adapter, the client code has to deal with each library directly:

```java
// Client code without Adapter
if (provider.equals("razorpay")) {
    String result = razorPay.executePayment(5000);
    if ("SUCCESS".equals(result)) { /* ... */ }
} else if (provider.equals("gpay")) {
    boolean result = googlePay.process(5000);
    if (result) { /* ... */ }
}
```

This causes several problems:

- **Client code is tied to every library.** It must know each method name and return type.
- **Repeated `if-else` logic** appears everywhere a payment is made.
- **Adding a new provider means changing client code,** which violates the Open/Closed Principle.
- **We cannot modify the third-party classes** to make them implement our interface.
- **Hard to test and maintain.** A change in one library's API ripples through the application.

## How the Adapter Pattern Solves It

Each adapter implements the interface the client expects and internally calls the incompatible class, converting the result:

```java
public class RazorPayAdapter implements PaymentProcessor {

    private final RazorPay razorPay;

    public RazorPayAdapter(RazorPay razorPay) {
        this.razorPay = razorPay;
    }

    @Override
    public int pay(double amount) {
        String result = razorPay.executePayment(amount);   // translate the call
        return "SUCCESS".equals(result) ? 1 : 0;           // translate the result
    }
}
```

The client now works with one type:

```java
PaymentProcessor processor = new RazorPayAdapter(new RazorPay());
processor.pay(5000);

processor = new GooglePayAdapter(new GooglePay());
processor.pay(3000);
```

The client never sees `executePayment()` or `process()`. To add a new provider, write a new adapter. Existing code stays untouched.

## Participants

| Role | Class | Responsibility |
|---|---|---|
| Target | `PaymentProcessor` | The interface the client expects |
| Adaptee | `RazorPay`, `GooglePay` | Existing classes with incompatible interfaces |
| Adapter | `RazorPayAdapter`, `GooglePayAdapter` | Implements the target and translates calls to the adaptee |
| Client | `Main` | Works only through the target interface |

## Class Diagram

```mermaid
classDiagram
    class PaymentProcessor {
        <<interface>>
        +pay(double amount) int
    }
    class RazorPayAdapter {
        -RazorPay razorPay
        +pay(double amount) int
    }
    class GooglePayAdapter {
        -GooglePay googlePay
        +pay(double amount) int
    }
    class RazorPay {
        +executePayment(double amount) String
    }
    class GooglePay {
        +process(double amount) boolean
    }

    PaymentProcessor <|.. RazorPayAdapter
    PaymentProcessor <|.. GooglePayAdapter
    RazorPayAdapter o--> RazorPay : wraps
    GooglePayAdapter o--> GooglePay : wraps
```

## Types of Adapter

### 1. Object Adapter (used in this project)

The adapter holds a **reference** to the adaptee and delegates to it. This is **composition**.

```java
public class GooglePayAdapter implements PaymentProcessor {
    private final GooglePay googlePay;          // has-a

    public GooglePayAdapter(GooglePay googlePay) {
        this.googlePay = googlePay;
    }

    @Override
    public int pay(double amount) {
        return googlePay.process(amount) ? 1 : 0;
    }
}
```

### 2. Class Adapter (uses inheritance)

The adapter **extends** the adaptee and implements the target interface at the same time.

```java
public class GooglePayClassAdapter extends GooglePay implements PaymentProcessor {

    @Override
    public int pay(double amount) {
        return process(amount) ? 1 : 0;         // is-a GooglePay
    }
}
```

Java does not support multiple class inheritance. This works only because the target (`PaymentProcessor`) is an interface. If the target were an abstract class, a class adapter would not be possible.

## Why Object Adapter Is Preferred

| Point | Object Adapter (composition) | Class Adapter (inheritance) |
|---|---|---|
| Relationship | has-a | is-a |
| Adapts subclasses of the adaptee | Yes, any subclass can be passed in | No, tied to one concrete class |
| Works with `final` adaptee classes | Yes | No, a final class cannot be extended |
| Flexibility at runtime | Adaptee can be swapped or mocked | Fixed at compile time |
| Coupling | Loose | Tight |
| Java's single inheritance limit | Not affected | Uses up the one `extends` slot |
| Can override adaptee behavior | Not directly | Yes |

This follows the principle **"favor composition over inheritance."** Class adapters are rarely needed, mainly when you must override some behavior of the adaptee.

## Project Structure

```
com/sm/dp/structural/adapter/
├── PaymentProcessor.java      (Target)
├── RazorPay.java              (Adaptee)
├── GooglePay.java             (Adaptee)
├── RazorPayAdapter.java       (Adapter)
├── GooglePayAdapter.java      (Adapter)
└── Main.java                  (Client)
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/structural/adapter/*.java
java -cp out com.sm.dp.structural.adapter.Main
```

## Sample Output

```
amount : 5000.0 paid using razorpay
amount 3000.0 paid using GPay
```

## Pros

- **Single Responsibility Principle:** conversion logic is separated from business logic.
- **Open/Closed Principle:** new adapters can be added without changing client code.
- **Reuses existing code,** including third-party and legacy classes that cannot be modified.
- **Client depends on an interface,** which makes switching providers and testing easier.

## Cons

- **More classes and indirection.** Each adaptee needs its own adapter.
- **Can hide a poor design.** If you control both sides, changing one interface directly may be simpler.
- **Slight overhead** from the extra delegation call.

## When to Use

- You want to use an existing class whose interface does not match what you need.
- You are integrating third-party libraries or SDKs, such as payment gateways.
- You are working with legacy code that cannot be changed.
- You want a consistent interface across several similar classes.

Examples in the Java library include `Arrays.asList()`, which adapts an array to the `List` interface, and `InputStreamReader`, which adapts a byte stream to a character reader.

## Adapter vs. Similar Patterns

| Pattern | Purpose |
|---|---|
| Adapter | Changes an interface so incompatible classes can work together |
| Decorator | Keeps the same interface and adds new behavior |
| Facade | Provides a simpler interface to a complex subsystem |
