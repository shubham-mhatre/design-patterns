package com.sm.dp.behavioral.command;

public class Main {

	public static void main(String[] args) {
		/*
		 * Fan is the Receiver that performs the actual operation. TV is also a
		 * Receiver.
		 */
		Fan fan = new Fan();
		Tv tv = new Tv();

		/*
		 * RemoteController is Invoker It triggers command execution without knowing the
		 * actual business logic.
		 */
		RemoteController remote = new RemoteController();

		// FanOnCommand -> concreate command : encapsulated request object
		//It implements the Command interface and defines the operation.
		remote.setCommand(new FanOnCommand(fan));
		remote.pressButton();

		remote.setCommand(new FanOffCommand(fan));
		remote.pressButton();

		remote.setCommand(new TvOnCommand(tv));
		remote.pressButton();

		remote.setCommand(new TvOffCommand(tv));
		remote.pressButton();

	}

}
