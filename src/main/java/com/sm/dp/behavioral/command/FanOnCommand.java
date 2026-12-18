package com.sm.dp.behavioral.command;

public class FanOnCommand implements Command {

	private Fan fan;

	public FanOnCommand(Fan fan) {
		this.fan = fan;
	}

	@Override
	public void execute() {
		fan.turnOn();
	}

}
