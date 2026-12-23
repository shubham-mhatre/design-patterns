package com.sm.dp.structural.adapter;

public class Main {

	public static void main(String[] args) {
		RazorPay razorPay= new RazorPay();
		PaymentProcessor razorPayAdapter = new RazorPayAdapter(razorPay);
		razorPayAdapter.pay(5000);
		
		GooglePay googlePay=new GooglePay();
		PaymentProcessor googlePayAdapter = new GooglePayAdapter(googlePay);
		googlePayAdapter.pay(3000);
		

	}

}
