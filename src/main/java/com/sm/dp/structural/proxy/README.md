# Proxy Design Pattern in Java

## Definition

The **Proxy** pattern is a structural design pattern that provides a **substitute or placeholder** for another object. The proxy has the same interface as the real object and **controls access to it**. It can do extra work, such as creating the object lazily, checking permissions or caching, before or after passing the call on.

## Real-Life Example

**A cheque or credit card is a proxy for cash.** It stands in for the money in your bank account. You can use it in place of the real thing, and the bank controls when and how the real money is accessed.

Other examples are a **receptionist** who screens visitors before they reach the manager, and a **thumbnail** that stands in for a large photo until you open it.

In this project, `ProxyImage` stands in for `RealImage` and loads the heavy image only when it is actually needed.

## The Problem Without the Proxy Pattern

Creating `RealImage` is expensive, because the constructor loads the file from disk. If the client creates it directly, the cost is paid immediately, even if the image is never displayed:

```java
Image image = new RealImage("Avengers-cover-photo.jpg");   // loads right away
// ... the user may never scroll to this image
```

Picture a page with 100 images. All 100 would be loaded when the page opens, which wastes time and memory.

You could add lazy loading or access checks inside `RealImage` itself, but that has drawbacks:

- It **mixes responsibilities.** Image logic and loading or access logic end up in the same class.
- You **may not be able to change** the class if it comes from a third-party library.
- Every client would have to remember to apply the same checks.

## How the Proxy Pattern Solves It

`ProxyImage` implements the same `Image` interface and creates the `RealImage` only on first use:

```java
public class ProxyImage implements Image {

    private final String filename;
    private Image realImage;

    public ProxyImage(String filename) {
        this.filename = filename;           // cheap, nothing is loaded yet
    }

    @Override
    public void display() {
        if (realImage == null) {
            realImage = new RealImage(filename);   // loaded on first call only
        }
        realImage.display();
    }
}
```

The client works with `Image` and cannot tell it is talking to a proxy.

## Participants

| Role | Class | Responsibility |
|---|---|---|
| **Subject** | `Image` | Common interface for the real object and the proxy |
| **Real Subject** | `RealImage` | The actual object that does the real, expensive work |
| **Proxy** | `ProxyImage` | Holds a reference to the real subject and controls access to it |
| **Client** | `Main` | Works only with the `Image` interface |

## Class Diagram

```mermaid
classDiagram
    class Image {
        <<interface>>
        +display()
    }
    class RealImage {
        -String fileName
        -loadImage()
        +display()
    }
    class ProxyImage {
        -String filename
        -Image realImage
        +display()
    }
    Image <|.. RealImage
    Image <|.. ProxyImage
    ProxyImage o--> RealImage : creates and delegates
```

## Flow of Execution

```
Main creates ProxyImage          -> nothing loaded yet
Main calls display() (1st time)  -> proxy creates RealImage -> "loading image file"
                                 -> RealImage.display()     -> "Displaying image file"
Main calls display() (2nd time)  -> RealImage already exists -> only "Displaying image file"
```

## Types of Proxy

| Type | Purpose | Example |
|---|---|---|
| **Virtual proxy** | Delays creation of an expensive object until it is needed (lazy loading) | `ProxyImage` in this project |
| **Protection proxy** | Checks permissions before allowing access | Only admins can call `deleteUser()` |
| **Remote proxy** | Represents an object that lives in another process or server | A Java RMI stub, or a REST client interface such as Feign |
| **Caching proxy** | Stores results of costly calls and reuses them | Returning a cached database result |
| **Logging or monitoring proxy** | Records calls and timings around the real object | Audit logging of method calls |

This project is a **virtual proxy**.

## Project Structure

```
com/sm/dp/structural/proxy/
├── Image.java        (Subject)
├── RealImage.java    (Real Subject)
├── ProxyImage.java   (Proxy)
└── Main.java         (Client)
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/structural/proxy/*.java
java -cp out com.sm.dp.structural.proxy.Main
```

## Sample Output

```
loading image file : Avengers-cover-photo.jpg
Displaying image file : Avengers-cover-photo.jpg
Displaying image file : Avengers-cover-photo.jpg
```

The image is **loaded once**, on the first `display()` call. The second call reuses it.

## Dynamic Proxy in Java

Writing a proxy class by hand for every interface gets repetitive. Java can generate one at runtime with `java.lang.reflect.Proxy`, for example to add logging to any interface:

```java
Image target = new RealImage("photo.jpg");

Image loggingProxy = (Image) Proxy.newProxyInstance(
        Image.class.getClassLoader(),
        new Class<?>[] { Image.class },
        (proxy, method, args) -> {
            System.out.println("Before " + method.getName());
            Object result = method.invoke(target, args);
            System.out.println("After " + method.getName());
            return result;
        });

loggingProxy.display();
```

This only works for interfaces. Libraries like CGLIB can proxy classes by generating subclasses.

## Spring Boot Use Case

**Proxies are a core part of how Spring works.** When you annotate a bean with `@Transactional`, `@Cacheable`, `@Async` or `@PreAuthorize`, Spring does not change your class. It wraps the bean in a **proxy** that adds the extra behavior around your method.

```java
@Service
public class ProductService {

    @Cacheable("products")                 // caching proxy
    public Product getProduct(Long id) {
        // slow database call, only runs on a cache miss
        return repository.findById(id).orElseThrow();
    }

    @Transactional                         // proxy opens and commits the transaction
    public void updatePrice(Long id, BigDecimal price) {
        Product p = repository.findById(id).orElseThrow();
        p.setPrice(price);
    }
}
```

What happens when a controller calls `productService.getProduct(5)`:

```
Controller -> Spring proxy -> [check cache] -> ProductService (real bean) -> database
```

The controller holds the proxy, not the real object. On a cache hit, the real method never runs.

Spring creates these proxies in two ways:

| Proxy type | Used when | How |
|---|---|---|
| **JDK dynamic proxy** | The bean implements an interface and JDK proxies are chosen | Generated with `java.lang.reflect.Proxy` |
| **CGLIB proxy** | The bean is a class | Generates a subclass of your class. This is the default in Spring Boot |

**Other Spring and Java examples:**
- **Hibernate / JPA lazy loading:** a `@ManyToOne(fetch = FetchType.LAZY)` association is a **virtual proxy**, and the real entity is loaded from the database only when you access it.
- **Spring Data JPA repositories:** the repository interface you write is implemented by a proxy that Spring creates at startup.
- **Spring Security method security:** `@PreAuthorize` is a **protection proxy**.

**Spring proxy gotchas:**
- **Self-invocation bypasses the proxy.** If one method in a class calls another method of the same class, as in `this.updatePrice(...)`, the call skips the proxy, so `@Transactional` or `@Cacheable` on the second method is not applied.
- **CGLIB cannot override `final` classes or methods,** so annotations on them have no effect.
- Proxied methods should usually be `public`.

## Advantages

- **Controls access** to the real object without changing its code.
- **Lazy initialization** saves time and memory when the object is not always needed.
- **Open/Closed Principle:** new proxies can be added without changing the real class or the client.
- **Separation of concerns.** Cross-cutting work such as caching, security and logging lives outside the business logic.
- The client is **unaware** of the proxy because the interface is the same.

## Disadvantages

- **More classes** and an extra layer of indirection.
- **Slight overhead** on each call, and a delay on the first call in a virtual proxy.
- **Harder to debug.** Stack traces include proxy frames, and the object you hold is not the real class.
- The lazy check in this project is **not thread-safe.** Two threads calling `display()` at the same time could both create a `RealImage`.

## Possible Improvement: Thread Safety

If the proxy is shared between threads, make the lazy initialization safe:

```java
@Override
public synchronized void display() {
    if (realImage == null) {
        realImage = new RealImage(filename);
    }
    realImage.display();
}
```

This is the simplest fix. Double-checked locking with a `volatile` field avoids locking on every call, but is more complex.

## When to Use

- An object is **expensive to create** and may not always be used (virtual proxy).
- You need to **check permissions** before calling the real object (protection proxy).
- The real object is **remote**, and you want it to look like a local one (remote proxy).
- You want to add **caching, logging or monitoring** without changing existing code.

## Proxy vs. Similar Patterns

| Pattern | Intent | Interface |
|---|---|---|
| **Proxy** | **Controls access** to an object. It often creates and manages the real object itself | Same as the real object |
| **Decorator** | **Adds new behavior** to an object that is given to it from outside | Same as the wrapped object |
| **Adapter** | **Converts** one interface into another | Different from the wrapped object |
