# Decorator Design Pattern in Java

## Overview

The **Decorator** pattern is a structural design pattern that adds behavior to an object dynamically by **wrapping** it in another object with the same interface. The original class is not modified.

## Real-World Example: Hotel Room Booking

A guest starts with a basic room and adds optional features such as an extra bed, Wi-Fi or AC. Each feature adds to the description and the cost.

| Item | Class | Cost |
|---|---|---|
| Basic room | `BasicRoom` | 2000 |
| Extra bed | `ExtraBedRoom` | +300 |
| Wi-Fi | `WifiRoom` | +300 |
| AC | `AcRoom` | +500 |

## Participants

| Role | Type | Responsibility |
|---|---|---|
| Component | `Room` | Declares `getDescription()` and `getCost()` |
| Concrete Component | `BasicRoom` | The object being decorated |
| Base Decorator | `RoomDecorator` | Implements `Room` and holds a reference to another `Room` |
| Concrete Decorators | `AcRoom`, `ExtraBedRoom`, `WifiRoom` | Add their own description and cost |
| Client | `Main` | Builds the combination of wrappers |

## Class Diagram

```mermaid
classDiagram
    class Room {
        <<interface>>
        +getDescription() String
        +getCost() int
    }
    class BasicRoom
    class RoomDecorator {
        <<abstract>>
        #Room room
    }
    class AcRoom
    class ExtraBedRoom
    class WifiRoom

    Room <|.. BasicRoom
    Room <|.. RoomDecorator
    RoomDecorator o--> Room : wraps
    RoomDecorator <|-- AcRoom
    RoomDecorator <|-- ExtraBedRoom
    RoomDecorator <|-- WifiRoom
```

## How It Works

```java
Room room = new BasicRoom();
room = new ExtraBedRoom(room);
room = new WifiRoom(room);
room = new AcRoom(room);
```

The final object is a chain of wrappers:

```
AcRoom ( WifiRoom ( ExtraBedRoom ( BasicRoom ) ) )
```

Calling `getCost()` travels inward to `BasicRoom`, and each layer adds its price on the way back:

```
2000 + 300 + 300 + 500 = 3100
```

`getDescription()` works the same way.

## Why Not Simply Use Inheritance?

Inheritance fixes behavior **at compile time**. To support every combination of features, you need a separate subclass for each one:

```
BasicRoom
├── RoomWithAc
├── RoomWithWifi
├── RoomWithExtraBed
├── RoomWithAcAndWifi
├── RoomWithAcAndExtraBed
├── RoomWithWifiAndExtraBed
└── RoomWithAcAndWifiAndExtraBed
```

This is called **class explosion**. With `n` optional features there are `2^n` combinations:

| Features | Classes with inheritance (all combinations) | Classes with decorator |
|---|---|---|
| 3 | 8 | 1 basic + 3 decorators |
| 5 | 32 | 1 basic + 5 decorators |
| 10 | 1024 | 1 basic + 10 decorators |

The decorator column does not count the `Room` interface or the `RoomDecorator` base class.

| Point | Inheritance | Decorator |
|---|---|---|
| When behavior is chosen | Compile time | Runtime |
| Adding a feature | May require many new subclasses | One new decorator class |
| Code reuse | Feature logic is often duplicated across subclasses | Each feature is written once |
| Same feature twice (two extra beds) | Needs another class or extra fields | Wrap twice |
| Relationship | "is-a" | "is-a" and "has-a" |

Java also allows a class to extend only **one** class, so you cannot combine `RoomWithAc` and `RoomWithWifi` by extending both.

Inheritance is still a good choice when the variations are few, fixed and not combined with each other.

## Project Structure

```
com/sm/dp/structural/decorator/
├── Room.java
├── BasicRoom.java
├── RoomDecorator.java
├── AcRoom.java
├── ExtraBedRoom.java
├── WifiRoom.java
└── Main.java
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/structural/decorator/*.java
java -cp out com.sm.dp.structural.decorator.Main
```

## Sample Output

```
Description You have selected room cost 2000
Description You have selected room with extra bed cost 2300
Description You have selected room with extra bed with wifi cost 2600
Description You have selected room with extra bed with wifi with AC cost 3100
```

## Advantages

- Features can be combined at runtime.
- **Open/Closed Principle:** add features without changing existing classes.
- **Single Responsibility Principle:** each decorator handles one feature.

## Disadvantages

- Produces many small objects and classes.
- Long wrapper chains can be harder to debug.
- Removing one layer from the middle of a chain is difficult.
- Wrapping order can matter if decorators do more than add, such as applying a percentage discount.

## Decorator in the Java Library

The `java.io` streams use this pattern:

```java
new BufferedReader(new InputStreamReader(System.in));
```
