package com.sm.dp.structural.decorator;

import java.util.Objects;

public abstract class RoomDecorator implements Room {
	protected final Room room;

	protected RoomDecorator(Room room) {
		this.room = Objects.requireNonNull(room);
	}

}
