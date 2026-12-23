package com.sm.dp.structural.adapter;

public class RazorPay {
	
	public String executePayment(double amount) {
		//business logic
		System.out.println("amount : "+amount +" paid using razorpay");
		return "SUCCESS";
	}

}
