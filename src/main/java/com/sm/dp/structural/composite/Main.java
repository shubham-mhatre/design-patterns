package com.sm.dp.structural.composite;

public class Main {

	public static void main(String[] args) {
		Developer dev1=new Developer("Gyan");
		Developer dev2=new Developer("Saptak");
		
		Manager manager1=new Manager("Tapan");
		manager1.addEmployees(dev1);
		manager1.addEmployees(dev2);
		
		manager1.showDetails();
		
		System.out.println("------------------");
		
		Manager manager2 = new Manager("Basant");
		Developer dev3=new Developer("Shubham");
		manager2.addEmployees(dev3);
		manager2.addEmployees(manager1);
		
		manager2.showDetails();
		
		System.out.println("------------------");
		
		Manager manager3 = new Manager("Manish");
		Developer dev4=new Developer("Darshan");
		Developer dev5=new Developer("Vandan");
		manager3.addEmployees(dev4);
		manager3.addEmployees(dev5);
		
		manager2.addEmployees(manager3);
		manager2.showDetails();

	}

}
