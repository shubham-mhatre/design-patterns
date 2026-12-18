# Command Design Pattern in Java

## Overview

The **Command** pattern is a behavioral design pattern that turns a **request into a standalone object**. That object holds everything needed to perform the action: which receiver to call and which method to run.

Because the request is now an object, it can be stored, passed around, queued, logged or undone like any other object.

## Real-World Example: Remote Controller

A remote has a button. It does not know whether it is switching on a fan or a TV. It just triggers whatever command is currently loaded.

| Role | Real-world analogy | Class in this project |
|---|---|---|
| Client | The person who sets up the remote | `Main` |
| Invoker | The remote's button | `RemoteController` |
| Command | The instruction written on the button | `Command` |
| Concrete Command | "Turn the fan on" | `FanOnCommand`, `FanOffCommand`, `TvOnCommand`, `TvOffCommand` |
| Receiver | The device that does the work | `Fan`, `Tv` |

## The Problem

Suppose `RemoteController` is written without the pattern:

```java
public void pressButton(String device, String action) {
    if (device.equals("fan") && action.equals("on")) {
        fan.turnOn();
    } else if (device.equals("fan") && action.equals("off")) {
        fan.turnOff();
    } else if (device.equals("tv") && action.equals("on")) {
        tv.turnOn();
    }
    // ... and so on for every new device and action
}
```

This causes several problems:

- **Tight coupling:** the remote knows about every device and every method.
- **Violates the Open/Closed Principle:** adding an AC or a light means editing `RemoteController`.
- **Growing conditionals:** the `if-else` chain gets longer and harder to maintain.
- **No reuse:** the same action cannot be triggered by another invoker, such as a mobile app or a voice assistant, without duplicating logic.
- **Hard to extend:** features like undo, queues, scheduling or logging have nowhere to live.

## The Solution

Wrap each action in its own object behind a common interface:

```java
public interface Command {
    void execute();
}
```

The invoker now only knows `Command`:

```java
public void pressButton() {
    if (command != null) {
        command.execute();
    }
}
```

It never knows or cares what the command does. To support a new device, add a new receiver and new command classes. `RemoteController` stays unchanged.

## Why Does It Work?

The pattern **decouples the object that asks for something (invoker) from the object that does it (receiver)**. The command object sits between them and carries the request.

```
Invoker  ──►  Command  ──►  Receiver
(button)     (instruction)   (device)
```

## Class Diagram

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute()
    }
    class FanOnCommand {
        -Fan fan
        +execute()
    }
    class FanOffCommand {
        -Fan fan
        +execute()
    }
    class TvOnCommand {
        -Tv tv
        +execute()
    }
    class TvOffCommand {
        -Tv tv
        +execute()
    }
    class Fan {
        +turnOn()
        +turnOff()
    }
    class Tv {
        +turnOn()
        +turnOff()
    }
    class RemoteController {
        -Command command
        +setCommand(Command)
        +pressButton()
    }

    Command <|.. FanOnCommand
    Command <|.. FanOffCommand
    Command <|.. TvOnCommand
    Command <|.. TvOffCommand
    FanOnCommand --> Fan
    FanOffCommand --> Fan
    TvOnCommand --> Tv
    TvOffCommand --> Tv
    RemoteController o--> Command
```

## Flow of Execution

```
Main creates Fan (receiver)
Main creates FanOnCommand(fan)
Main calls remote.setCommand(command)
Main calls remote.pressButton()
    └─► RemoteController calls command.execute()
            └─► FanOnCommand calls fan.turnOn()
                    └─► prints "Fan is on"
```

## Rules and Crux of the Pattern

1. **Encapsulate the request as an object.** Every action becomes its own class, such as `FanOnCommand`.
2. **Use a single common interface.** All commands implement `Command` with an `execute()` method, so the invoker can treat them all the same way.
3. **The command holds a reference to its receiver.** It is created with the receiver it will act on.
4. **The invoker knows only the `Command` interface.** It has no knowledge of receivers or business logic.
5. **The receiver does the real work.** Commands should delegate to it and contain little logic of their own.
6. **The client wires everything together.** It creates receivers, creates commands with those receivers, and hands the commands to the invoker.

**The crux:** the invoker triggers, the receiver performs, and the command object connects the two.

## Project Structure

```
com/sm/dp/behavioral/command/
├── Command.java
├── Fan.java
├── Tv.java
├── FanOnCommand.java
├── FanOffCommand.java
├── TvOnCommand.java
├── TvOffCommand.java
├── RemoteController.java
└── Main.java
```

## How to Run

From the source root (the folder containing `com`):

```bash
javac -d out com/sm/dp/behavioral/command/*.java
java -cp out com.sm.dp.behavioral.command.Main
```

## Sample Output

```
Fan is on
Fan is off
Tv is on
Tv is off
```

## Advantages

- **Loose coupling** between invoker and receiver.
- **Open/Closed Principle:** new commands can be added without changing the invoker.
- **Single Responsibility Principle:** each command class does one thing.
- **Commands are reusable.** The same command can be attached to a remote button, a mobile app or a voice command.
- **Enables advanced features** like undo/redo, queuing, scheduling, logging and macros.

## Disadvantages

- **More classes.** Each action needs its own command class, even for simple operations.
- **Extra layer of indirection** can feel heavy for small programs.

## When to Use

- You want to parameterize an object with an action, as the remote does with its button.
- You need to queue, schedule or log operations.
- You need undo/redo.
- You want to decouple the sender of a request from the code that handles it.

Common real-world uses include GUI buttons and menu items, task queues and job schedulers, transaction logs and text editor undo.

## Possible Extensions

**Undo support:** add `undo()` to the interface.

```java
public interface Command {
    void execute();
    void undo();
}
```

Each command reverses its own action, for example `FanOnCommand.undo()` calls `fan.turnOff()`. Keep executed commands in a `Stack<Command>` to undo them in reverse order.

**Macro command:** one command that runs several others.

```java
public class MacroCommand implements Command {
    private final List<Command> commands;

    public MacroCommand(List<Command> commands) {
        this.commands = commands;
    }

    @Override
    public void execute() {
        commands.forEach(Command::execute);
    }
}
```

This allows a "Turn everything on" button.

**Lambdas:** because `Command` has a single method, it is a functional interface. In Java 8 and later you can write the following instead of creating a class for each action:

```java
remote.setCommand(() -> fan.turnOn());
```

The explicit classes are better for teaching and when commands need state or undo.

## Command vs. Similar Patterns

| Pattern | Focus |
|---|---|
| Command | Wraps a request as an object so it can be passed, stored or undone |
| Strategy | Swaps interchangeable algorithms for the same task |
| Observer | Notifies many objects when something changes |
