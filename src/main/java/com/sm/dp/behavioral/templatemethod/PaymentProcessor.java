package com.sm.dp.behavioral.templatemethod;

//parent class
public abstract class PaymentProcessor {

	public final void processPayment() {
		validate();
		authenticate();
		process();
		sendNotification();
	}
	
	protected void validate() {
		System.out.println("validating payment . . .");
	}
	
	protected void authenticate() {
		System.out.println("performing authentication for payment . . .");
	}
	
	protected abstract void process();
	
	protected void sendNotification() {
		System.out.println("sending notification . . . ");
	}
}
