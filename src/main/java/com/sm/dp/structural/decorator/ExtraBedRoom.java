package com.sm.dp.structural.decorator;

public class ExtraBedRoom extends RoomDecorator{
	
	public ExtraBedRoom(Room room) {
		super(room);
	}

	
	@Override
	public String getDescription() {
		return room.getDescription() + " with extra bed";
	}
	
	@Override
	public int getCost() {
		return room.getCost() + 300;
	}

}
