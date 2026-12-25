package com.sm.dp.behavioral.templatemethod;

public class Main {

	public static void main(String[] args) {
		PaymentProcessor razorPay = new CreditCard();
		razorPay.processPayment();
		
		System.out.println("---------------------");
		
		PaymentProcessor googlePay = new NetBanking();
		googlePay.processPayment();

	}

}
