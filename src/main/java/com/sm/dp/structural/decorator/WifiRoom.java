package com.sm.dp.structural.decorator;

public class WifiRoom extends RoomDecorator{

	public WifiRoom(Room room) {
		super(room);
	}

	@Override
	public String getDescription() {
		return room.getDescription() + " with wifi";
	}

	@Override
	public int getCost() {
		return room.getCost() + 300;
	}

}
