package com.sm.dp.structural.decorator;

public class Main {

	public static void main(String[] args) {
		Room room = new BasicRoom();
		System.out.println("Description " + room.getDescription() + " cost " + room.getCost());
		
		room = new ExtraBedRoom(room);
		System.out.println("Description " + room.getDescription() + " cost " + room.getCost());

		room = new WifiRoom(room);
		System.out.println("Description " + room.getDescription() + " cost " + room.getCost());
	
		room = new AcRoom(room);
		System.out.println("Description " + room.getDescription() + " cost " + room.getCost());
	}

}
