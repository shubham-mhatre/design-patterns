package com.sm.dp.structural.adapter;

public class RazorPayAdapter implements PaymentProcessor{
	
	private final RazorPay razorPay;
	public RazorPayAdapter(RazorPay razorPay) {
		this.razorPay=razorPay;
	}

	@Override
	public int pay(double amount) {
		String result=razorPay.executePayment(amount);
		if("SUCCESS".equals(result)) {
			return 1;
		}
		return 0;
	}

}
