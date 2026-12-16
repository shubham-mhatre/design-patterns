package com.sm.dp.behavioral.observer;

public class Subscriber implements Observer {

	private String name;

	public Subscriber(String name) {
		super();
		this.name = name;
	}

	@Override
	public void update(String title) {
		System.out.println("new video uploaded : title : " + title + " notification received by: " + this.name);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
