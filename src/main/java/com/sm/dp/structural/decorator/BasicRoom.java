package com.sm.dp.structural.decorator;

public class BasicRoom implements Room{

	@Override
	public String getDescription() {
		
		return "You have selected room";
	}

	@Override
	public int getCost() {
		return 2000;
	}

}
