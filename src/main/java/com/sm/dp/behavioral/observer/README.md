# Observer Design Pattern in Java

## Overview

The **Observer** pattern is a behavioral design pattern that defines a **one-to-many** relationship between objects. When one object (the **subject**) has something new to report, all of its registered **observers** are notified automatically.

It is closely related to the publish-subscribe idea. In classic Observer, the subject holds references to its observers and calls them directly. Publish-subscribe systems usually place a broker between the two.

## Real-World Example: YouTube Channel

When a channel uploads a video, every subscriber gets a notification. Someone who unsubscribes stops receiving them.

## Problem It Solves

Without this pattern, `Channel` would need to know about each concrete subscriber, or subscribers would have to keep checking for new videos. With it, `Channel` depends only on the `Observer` interface.

## Participants

| Role | Type | Responsibility |
|---|---|---|
| Subject | `Subject` | Declares `subscribe`, `unsubscribe` and `notifySubscribers` |
| Concrete Subject | `Channel` | Keeps the list of observers and notifies them on upload |
| Observer | `Observer` | Declares `update(String title)` |
| Concrete Observer | `Subscriber` | Prints the notification it receives |
| Client | `ObserverMain` | Creates the objects and connects them |

## Class Diagram

```mermaid
classDiagram
    class Subject {
        <<interface>>
        +subscribe(Observer sub)
        +unsubscribe(Observer sub)
        +notifySubscribers(String title)
    }
    class Observer {
        <<interface>>
        +update(String title)
    }
    class Channel {
        -String name
        -List~Observer~ observers
        +uploadVideo(String title)
    }
    class Subscriber {
        -String name
        +update(String title)
        +getName() String
        +setName(String name)
    }
    Subject <|.. Channel
    Observer <|.. Subscriber
    Channel o--> "0..*" Observer
```

## How It Works

1. A `Channel` is created.
2. `Subscriber` objects register using `subscribe()`. Null values and repeat registrations of the same object are ignored.
3. `uploadVideo()` prints a message and calls `notifySubscribers()`.
4. `notifySubscribers()` calls `update()` on each observer in subscription order.
5. `unsubscribe()` removes an observer, so it receives no further updates.

## Project Structure

```
com/sm/dp/behavioral/observer/
├── Subject.java
├── Observer.java
├── Channel.java
├── Subscriber.java
└── ObserverMain.java
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/behavioral/observer/*.java
java -cp out com.sm.dp.behavioral.observer.ObserverMain
```

## Sample Output

```
shubham-gaming uploaded a new video: GTA-6 Gameplay
new video uploaded : title : GTA-6 Gameplay notification received by: Aai
new video uploaded : title : GTA-6 Gameplay notification received by: shubhangi
new video uploaded : title : GTA-6 Gameplay notification received by: sachin
new video uploaded : title : GTA-6 Gameplay notification received by: sanmesh
new video uploaded : title : GTA-6 Gameplay notification received by: pawan

After unsubscribing sachin:
shubham-gaming uploaded a new video: GTA-6 Mission 2
new video uploaded : title : GTA-6 Mission 2 notification received by: Aai
new video uploaded : title : GTA-6 Mission 2 notification received by: shubhangi
new video uploaded : title : GTA-6 Mission 2 notification received by: sanmesh
new video uploaded : title : GTA-6 Mission 2 notification received by: pawan
```

## Advantages

- **Loose coupling:** the subject knows observers only through an interface.
- **Open/Closed Principle:** new observer types can be added without changing `Channel`.
- **Runtime flexibility:** observers can subscribe and unsubscribe at any time.

## Disadvantages

- Observers that are never unsubscribed can cause memory leaks.
- A slow observer delays the others, because notification is synchronous.
- An exception thrown by one observer stops the remaining notifications.
- Chains of updates can be hard to trace and debug.

## When to Use

- A change in one object should trigger actions in others.
- The number or type of dependent objects is not known in advance.
- Examples include GUI event listeners, notification systems and stock price alerts.

## Possible Improvements

- Use `CopyOnWriteArrayList` if observers may subscribe or unsubscribe during a notification, or from multiple threads. With `ArrayList`, this can throw `ConcurrentModificationException` or behave unpredictably.
- Catch exceptions around each `update()` call so one failure does not block the rest.

> **Note:** `java.util.Observer` and `java.util.Observable` have been deprecated since Java 9. This project defines its own interfaces.
