# Chain of Responsibility Design Pattern in Java

## Definition

The **Chain of Responsibility** pattern is a behavioral design pattern that passes a request along a **chain of handlers**. Each handler decides either to **handle the request** or to **pass it to the next handler**.

The sender does not know which handler will process the request. It only knows the first handler in the chain.

## Real-Life Example

**Leave approval in a company.** You submit a leave request:

- A short leave is approved by your **manager**.
- A longer leave is beyond the manager's authority, so it goes to the **senior manager**.
- An even longer leave goes to the **director**.
- If it is too long for everyone, it is **rejected**.

Other examples are **customer support escalation** (Level 1, then Level 2, then Level 3), an **ATM cash dispenser** (tries 2000 notes, then 500, then 100) and an **expense approval process**.

## The Problem Without the Pattern

All the approval rules end up in one place, in a long `if-else` chain:

```java
public void approveLeave(String role, int days) {
    if (days < 2) {
        System.out.println("manager approves " + days + " days");
    } else if (days < 5) {
        System.out.println("senior manager approves " + days + " days");
    } else if (days < 10) {
        System.out.println("director approves " + days + " days");
    } else {
        System.out.println("rejected");
    }
}
```

This causes several problems:

- **Tight coupling.** The sender depends on every possible approver and their rules.
- **Violates the Open/Closed Principle.** Adding a new level, such as HR or a VP, means editing this method.
- **The method keeps growing** and becomes harder to read and test.
- **No flexibility.** You cannot reorder or reconfigure approvers at runtime, or use a different chain for different cases.
- **Single Responsibility is broken.** One class knows the rules of every approver.

## How the Pattern Solves It

Each approver is its own class that extends a common base class, `LeaveApprover`. The base class holds a link to the next approver:

```java
public abstract class LeaveApprover {

    protected LeaveApprover next;

    public void setNextApprover(LeaveApprover next) {
        this.next = next;
    }

    protected void forwardRequest(int days) {
        if (next != null) {
            next.approveLeave(days);
        } else {
            System.out.println("No approver available. Leave rejected.");
        }
    }

    public abstract void approveLeave(int days);
}
```

Each concrete handler either handles the request or forwards it:

```java
public class Manager extends LeaveApprover {
    @Override
    public void approveLeave(int days) {
        if (days < 2) {
            System.out.println("manager approve leave of " + days + " days");
        } else {
            forwardRequest(days);          // not my limit, pass it on
        }
    }
}
```

The chain is built once by the client:

```java
manager.setNextApprover(seniorManager);
seniorManager.setNextApprover(director);

manager.approveLeave(8);    // always start at the first handler
```

## Participants

| Role | Class | Responsibility |
|---|---|---|
| **Handler** | `LeaveApprover` | Declares `approveLeave()` and holds the link to the next handler |
| **Concrete Handlers** | `Manager`, `SeniorManager`, `Director` | Handle requests they are responsible for, otherwise forward them |
| **Client** | `Main` | Builds the chain and sends requests to the first handler |

## Approval Rules in This Project

| Handler | Approves | Otherwise |
|---|---|---|
| `Manager` | fewer than 2 days | forwards |
| `SeniorManager` | fewer than 5 days | forwards |
| `Director` | fewer than 10 days | rejects (end of chain) |

## Class Diagram

```mermaid
classDiagram
    class LeaveApprover {
        <<abstract>>
        #LeaveApprover next
        +setNextApprover(LeaveApprover)
        #forwardRequest(int days)
        +approveLeave(int days)*
    }
    class Manager {
        +approveLeave(int days)
    }
    class SeniorManager {
        +approveLeave(int days)
    }
    class Director {
        +approveLeave(int days)
    }
    LeaveApprover <|-- Manager
    LeaveApprover <|-- SeniorManager
    LeaveApprover <|-- Director
    LeaveApprover o--> LeaveApprover : next
```

## Flow of Execution

For `approveLeave(8)`:

```
Client ──► Manager         (8 is not < 2)  ──► forward
              └──► SeniorManager  (8 is not < 5)  ──► forward
                        └──► Director        (8 < 10)   ──► approved, chain stops
```

## Rules and Crux of the Pattern

1. **Give all handlers a common interface or base class,** so the client can treat the chain as a single object.
2. **Each handler holds a reference to the next handler.** This reference creates the chain.
3. **Each handler has two choices:** handle the request, or pass it on.
4. **The client talks only to the first handler.** It does not know who will finally process the request.
5. **Decide what happens at the end of the chain.** Here the `Director` rejects the request. `forwardRequest()` also provides a fallback message if the chain ends without a handler.
6. **The chain is assembled outside the handlers,** so it can be reordered or extended without changing them.

## Project Structure

```
com/sm/dp/behavioral/chainofresponsibility/
├── LeaveApprover.java   (Handler)
├── Manager.java         (Concrete Handler)
├── SeniorManager.java   (Concrete Handler)
├── Director.java        (Concrete Handler)
└── Main.java            (Client)
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/behavioral/chainofresponsibility/*.java
java -cp out com.sm.dp.behavioral.chainofresponsibility.Main
```

## Sample Output

```
manager approve leave of 1 days
--------------------------
manager could not approve the leaves. passing to next handler
senior approve leave of 4 days
--------------------------
manager could not approve the leaves. passing to next handler
senior manager could not approve the leaves. passing to next handler
Director approves leave of 8 days
--------------------------
manager could not approve the leaves. passing to next handler
senior manager could not approve the leaves. passing to next handler
Leaves of 13 days could not be approve. rejected
```

## Two Styles of the Pattern

| Style | Behavior | Example |
|---|---|---|
| **First handler wins** (this project) | The request stops at the first handler that can handle it | Leave approval, support escalation |
| **Pass-through** | Every handler does some work and then passes the request on. Any handler may also stop it | Servlet filters, Spring Security filters, logging and validation pipelines |

## Spring Boot Use Case

### 1. Request filters in a web application

The best-known example is the **servlet filter chain**, which Spring Boot and Spring Security are built on. Each filter either rejects the request or calls `chain.doFilter()` to pass it on.

```java
@Component
@Order(1)
public class ApiKeyFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if (!"my-secret".equals(request.getHeader("X-API-KEY"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;                              // chain stops here
        }
        chain.doFilter(request, response);       // pass to the next filter
    }
}
```

You can add further filters with `@Order(2)` and `@Order(3)`, such as a rate limiter and a request logger. They run in order, and any of them can stop the request. Spring Security itself is a `SecurityFilterChain`, a chain of filters for CORS, authentication, authorization and more.

### 2. Business rule chain: leave approval API

Spring can inject all beans of a type as a list sorted by `@Order`, which is a convenient way to build the chain:

```java
public abstract class LeaveApprover {
    private LeaveApprover next;

    public void setNext(LeaveApprover next) { this.next = next; }

    public String approve(int days) {
        if (canApprove(days)) {
            return handle(days);
        }
        if (next == null) {
            return "Rejected: no approver for " + days + " days";
        }
        return next.approve(days);
    }

    protected abstract boolean canApprove(int days);
    protected abstract String handle(int days);
}

@Component @Order(1)
public class ManagerApprover extends LeaveApprover {
    protected boolean canApprove(int days) { return days < 2; }
    protected String handle(int days) { return "Manager approved " + days + " day(s)"; }
}

@Component @Order(2)
public class SeniorManagerApprover extends LeaveApprover {
    protected boolean canApprove(int days) { return days < 5; }
    protected String handle(int days) { return "Senior manager approved " + days + " day(s)"; }
}

@Component @Order(3)
public class DirectorApprover extends LeaveApprover {
    protected boolean canApprove(int days) { return days < 10; }
    protected String handle(int days) { return "Director approved " + days + " day(s)"; }
}
```

```java
@Service
public class LeaveService {

    private final LeaveApprover first;

    // Spring injects the approvers sorted by @Order
    public LeaveService(List<LeaveApprover> approvers) {
        for (int i = 0; i < approvers.size() - 1; i++) {
            approvers.get(i).setNext(approvers.get(i + 1));
        }
        this.first = approvers.get(0);
    }

    public String requestLeave(int days) {
        return first.approve(days);
    }
}

@RestController
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping("/{days}")
    public String request(@PathVariable int days) {
        return leaveService.requestLeave(days);
    }
}
```

To add an HR approver, create one more `@Component` with an `@Order` value. No existing class changes. This version returns a result instead of printing, which is what a REST API needs. I haven't compiled it, so treat it as an illustration.

**Other places this fits:** order processing checks (stock, then payment, then fraud), validation pipelines, discount rules, and approval workflows such as loans and expenses.

## Advantages

- **Decouples sender and receiver.** The client does not know which handler will act.
- **Open/Closed Principle:** new handlers can be added without changing existing ones.
- **Single Responsibility Principle:** each handler contains one rule.
- **Flexible.** The order of handlers can be changed, and handlers can be added or removed, even at runtime.

## Disadvantages

- **No guarantee a request is handled.** It can fall off the end of the chain, so the end needs a deliberate fallback.
- **Harder to debug.** The request passes through many objects, so it is not obvious who handled it.
- **Misconfiguration risk.** A missing or wrong `setNextApprover()` call silently breaks the chain.
- **Slight performance cost** for long chains, since the request travels through each handler.
- **Possible cycles** if the chain is wired incorrectly.

## When to Use

- More than one object may handle a request, and the right one is not known in advance.
- You want to send a request without naming the receiver.
- The set of handlers, or their order, should be configurable.
- You want to avoid a long `if-else` chain of rules.

## Chain of Responsibility vs. Similar Patterns

| Pattern | Difference |
|---|---|
| **Chain of Responsibility** | A request moves along a chain until a handler handles it. Any handler can stop it |
| **Decorator** | Wraps an object and always delegates after adding behavior. It does not decide whether to handle the request |
| **Command** | Turns a request into an object. It can be passed along a chain, but the pattern is about encapsulating the request |
| **if-else chain** | Same idea, but every rule is in one class and cannot be reconfigured |

## Possible Improvements

- **Validate input.** `approveLeave(0)` or a negative number is currently approved by the `Manager`.
- **Avoid repeated logic.** Each handler repeats the "can I handle this? otherwise forward" check. Moving it into the base class as a template method, as in the Spring example above, removes the duplication.
- **Make limits configurable.** Pass the day limit into each handler's constructor instead of hard-coding it.
- **Return a result** such as an enum or object instead of printing, so callers can act on the outcome.
