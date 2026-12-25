package com.sm.dp.structural.composite;

//leaf
public class Developer implements Employee{

	private final String name;
	public Developer(String name) {
		this.name=name;
	}
	
	@Override
	public void showDetails() {
		System.out.println("Developer name : "+name);
		
	}

	
}
