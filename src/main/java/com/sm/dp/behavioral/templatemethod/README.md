# Template Method Design Pattern in Java

## Definition

The **Template Method** pattern is a behavioral design pattern that defines the **skeleton of an algorithm in a base class** and lets subclasses fill in specific steps **without changing the overall structure** of the algorithm.

The base class controls the order of the steps. Subclasses control the details of some of them.

## The Problem It Solves

Say you support two payment methods. Both follow the same flow: validate, authenticate, process, notify. Only the "process" step differs.

Without the pattern, each class repeats the whole flow:

```java
public class CreditCard {
    public void processPayment() {
        System.out.println("validating payment . . .");
        System.out.println("performing authentication for payment . . .");
        System.out.println("processing payment using Credit Card");   // only this differs
        System.out.println("sending notification . . .");
    }
}

public class NetBanking {
    public void processPayment() {
        System.out.println("validating payment . . .");
        System.out.println("performing authentication for payment . . .");
        System.out.println("processing payment using NetBanking");    // only this differs
        System.out.println("sending notification . . .");
    }
}
```

This causes several problems:

- **Duplicated code.** The common steps are copied into every class.
- **Hard to change.** Adding a "fraud check" step means editing every payment class.
- **Easy to get wrong.** One class may skip a step or run the steps in a different order, such as processing before authentication.
- **No single place** defines what the payment flow is.

## How the Template Method Pattern Solves It

The parent class defines the flow once, in a method that subclasses **cannot override**:

```java
public abstract class PaymentProcessor {

    public final void processPayment() {      // the template method
        validate();
        authenticate();
        process();                            // the step that varies
        sendNotification();
    }

    protected void validate()         { ... } // common step
    protected void authenticate()     { ... } // common step
    protected abstract void process();        // subclass must implement
    protected void sendNotification() { ... } // common step
}
```

Each subclass only provides what is different:

```java
public class CreditCard extends PaymentProcessor {
    @Override
    protected void process() {
        System.out.println("processing payment using Credit Card");
    }
}
```

The order of steps is now written in one place and no subclass can change it.

## Real-Life Example

**Making a hot beverage** follows the same recipe whether it is tea or coffee:

1. Boil water *(same)*
2. Brew or steep *(differs: coffee grounds vs. tea leaves)*
3. Pour into a cup *(same)*
4. Add extras *(differs: sugar and milk vs. lemon)*

The recipe (the template) is fixed. Only certain steps change.

Other examples are **cooking from a base recipe**, **a university admission process** (apply, verify documents, interview, admit) and **a daily routine at a bank branch**.

## Participants

| Role | Class | Responsibility |
|---|---|---|
| **Abstract Class** | `PaymentProcessor` | Defines the template method and the steps |
| **Template Method** | `processPayment()` | The final method that fixes the order of steps |
| **Concrete Class** | `CreditCard`, `NetBanking` | Implement the steps that vary |
| **Client** | `Main` | Calls the template method on any subclass |

## Types of Steps

| Step type | In this project | Subclass must override? |
|---|---|---|
| **Abstract step** | `process()` | Yes |
| **Concrete step** | `validate()`, `authenticate()`, `sendNotification()` | No. Default behavior is provided |
| **Hook** | `validate()`, `authenticate()`, `sendNotification()` | Optional. Override only if you need different behavior |

A hook is a step with a default implementation that subclasses may override. For example, a `NetBanking` class could override `authenticate()` to require OTP verification.

## Class Diagram

```mermaid
classDiagram
    class PaymentProcessor {
        <<abstract>>
        +processPayment()* final
        #validate()
        #authenticate()
        #process()*
        #sendNotification()
    }
    class CreditCard {
        #process()
    }
    class NetBanking {
        #process()
    }
    PaymentProcessor <|-- CreditCard
    PaymentProcessor <|-- NetBanking
```

## Rules and Crux of the Pattern

1. **Make the template method `final`.** This stops subclasses from changing the algorithm's structure.
2. **Put common steps in the base class** so they are written once.
3. **Declare varying steps `abstract`** (mandatory) **or as hooks** (optional).
4. **Make step methods `protected`.** They are for the subclasses, not for outside callers.
5. **Subclasses do not call the steps themselves.** The base class calls them, which is known as the **Hollywood Principle**: "Don't call us, we'll call you."

## Project Structure

```
com/sm/dp/behavioral/templatemethod/
├── PaymentProcessor.java   (Abstract class with the template method)
├── CreditCard.java         (Concrete class)
├── NetBanking.java         (Concrete class)
└── Main.java               (Client)
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/behavioral/templatemethod/*.java
java -cp out com.sm.dp.behavioral.templatemethod.Main
```

## Sample Output

```
validating payment . . .
performing authentication for payment . . .
processing payment using Credit Card
sending notification . . . 
---------------------
validating payment . . .
performing authentication for payment . . .
processing payment using NetBanking
sending notification . . . 
```

## Spring Boot Use Case: Payment Service

Here the same idea is used in a Spring Boot REST application. Each processor is a Spring bean, and Spring injects all of them into a service as a map keyed by bean name.

```java
public record PaymentRequest(String userEmail, double amount) {}
public record PaymentResult(String status, String message) {}
```

```java
// Abstract class with the template method
public abstract class PaymentProcessor {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessor.class);

    public final PaymentResult processPayment(PaymentRequest request) {   // template method
        validate(request);
        authenticate(request);
        PaymentResult result = process(request);
        sendNotification(request, result);
        return result;
    }

    protected void validate(PaymentRequest request) {
        if (request.amount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    protected void authenticate(PaymentRequest request) {
        log.info("Authenticating user {}", request.userEmail());
    }

    protected abstract PaymentResult process(PaymentRequest request);

    protected void sendNotification(PaymentRequest request, PaymentResult result) {
        log.info("Notifying {} : {}", request.userEmail(), result.message());
    }
}
```

```java
@Service("creditCard")
public class CreditCardProcessor extends PaymentProcessor {
    @Override
    protected PaymentResult process(PaymentRequest request) {
        // call card gateway here
        return new PaymentResult("SUCCESS", "Paid " + request.amount() + " by credit card");
    }
}

@Service("netBanking")
public class NetBankingProcessor extends PaymentProcessor {

    @Override
    protected void authenticate(PaymentRequest request) {     // overriding a hook
        super.authenticate(request);
        // additionally verify OTP
    }

    @Override
    protected PaymentResult process(PaymentRequest request) {
        // call bank API here
        return new PaymentResult("SUCCESS", "Paid " + request.amount() + " by net banking");
    }
}
```

```java
@Service
public class PaymentService {

    private final Map<String, PaymentProcessor> processors;   // Spring injects bean name -> bean

    public PaymentService(Map<String, PaymentProcessor> processors) {
        this.processors = processors;
    }

    public PaymentResult pay(String type, PaymentRequest request) {
        PaymentProcessor processor = processors.get(type);
        if (processor == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + type);
        }
        return processor.processPayment(request);
    }
}

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{type}")
    public PaymentResult pay(@PathVariable String type, @RequestBody PaymentRequest request) {
        return paymentService.pay(type, request);
    }
}
```

`POST /payments/creditCard` and `POST /payments/netBanking` run the same flow with different `process()` steps. Adding UPI means adding one new `@Service("upi")` class. Nothing else changes.

> **Spring gotcha:** Spring creates proxies for beans that use annotations like `@Transactional`. Proxies cannot intercept `final` methods, so do not rely on `@Transactional` on the `final` template method. Put such annotations on a service that calls it, or on the overridable step methods.

### Template Method inside Spring itself

- **`OncePerRequestFilter`:** `doFilter()` is the template and you implement `doFilterInternal()`. This is the usual base class for custom filters, such as JWT filters.
- **`HttpServlet`:** `service()` decides whether to call `doGet()`, `doPost()` and so on. You override the ones you need.
- **`AbstractApplicationContext.refresh()`:** defines the fixed startup sequence of the Spring container, with hook methods for subclasses.
- **`JdbcTemplate` and `RestTemplate`:** despite the name, these use a callback variant of the idea. The template handles connections and resources, and you supply the varying part as a callback or lambda.

## Advantages

- **No code duplication.** Common steps live in one place.
- **Consistent flow.** Every subclass is forced to follow the same order.
- **Easy to extend.** A new variation is a new subclass.
- **Easy to change the flow.** Adding a step to the template updates all subclasses at once.

## Disadvantages

- **Relies on inheritance,** so subclasses are tightly coupled to the parent and a Java class can extend only one parent.
- **The flow is fixed at compile time.** You cannot switch steps at runtime.
- **Harder to follow.** Behavior is split between the parent and subclasses.
- **Risk of breaking the contract.** A subclass that overrides a hook in an unexpected way can violate the Liskov Substitution Principle.
- **Many steps mean many subclass methods,** which makes the base class hard to maintain.

## When to Use

- Several classes share the same overall algorithm but differ in a few steps.
- You want to **control which parts** of an algorithm can be customized.
- You want to avoid duplicating code across similar classes.

## Template Method vs. Strategy

| Point | Template Method | Strategy |
|---|---|---|
| Mechanism | **Inheritance** | **Composition** |
| What varies | Individual steps of one algorithm | The whole algorithm |
| When chosen | Compile time (which subclass) | Runtime (which strategy object) |
| Who controls the flow | The base class | The context, which delegates entirely |

If you need to swap behavior at runtime, or you want to avoid inheritance, Strategy is usually the better choice.
