package com.sm.dp.behavioral.templatemethod;

public class CreditCard extends PaymentProcessor{

	@Override
	protected void process() {
		System.out.println("processing payment using Credit Card");
	}

	
}
