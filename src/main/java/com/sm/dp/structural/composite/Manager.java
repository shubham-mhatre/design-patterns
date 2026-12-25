package com.sm.dp.structural.composite;

import java.util.ArrayList;
import java.util.List;

//composite
public class Manager implements Employee {

	private final String name;

	private final List<Employee> employees = new ArrayList<>();

	public Manager(String name) {
		this.name = name;
	}

	public void addEmployees(Employee employee) {
		if (employee == null) {
			throw new IllegalArgumentException("Employee cannot be null");
		}

		// Prevent direct and indirect circular references
		if (employee == this || createsCycle(employee)) {
			throw new IllegalArgumentException("Circular reference is not allowed");
		}
		employees.add(employee);
	}

	public void removeEmployees(Employee employee) {
		employees.remove(employee);
	}

	@Override
	public void showDetails() {
		System.out.println("+ Manager name : " + name);

		for (Employee emp : employees) {
			emp.showDetails();
		}

	}

	// handles circular reference
	/*
	 * manager1.addEmployees(manager2); 
	 * manager2.addEmployees(manager1);
	 */
	private boolean createsCycle(Employee employee) {

		if (!(employee instanceof Manager)) {
			return false;
		}

		Manager manager = (Manager) employee;

		// Check whether this manager already exists
		// somewhere inside the employee hierarchy.
		if (manager == this) {
			return true;
		}

		for (Employee emp : manager.employees) {
			if (createsCycle(emp)) {
				return true;
			}
		}

		return false;
	}

}
