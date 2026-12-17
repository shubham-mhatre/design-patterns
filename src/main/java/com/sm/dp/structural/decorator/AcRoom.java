package com.sm.dp.structural.decorator;

public class AcRoom extends RoomDecorator{

	public AcRoom(Room room) {
		super(room);
	}

	@Override
	public String getDescription() {
		return room.getDescription() + " with AC";
	}

	@Override
	public int getCost() {
		return room.getCost() + 500;
	}

}
