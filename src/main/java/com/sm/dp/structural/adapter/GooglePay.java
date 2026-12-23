package com.sm.dp.structural.adapter;

public class GooglePay {

	public boolean process(double amount) {
		//business logic
		System.out.println("amount "+amount +" paid using GPay");
		return true;
	}
}
