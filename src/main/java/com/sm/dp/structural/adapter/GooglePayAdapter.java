package com.sm.dp.structural.adapter;

public class GooglePayAdapter implements PaymentProcessor{
	
	private final GooglePay googlePay;
	public GooglePayAdapter(GooglePay googlePay) {
		this.googlePay=googlePay;
	}

	@Override
	public int pay(double amount) {
		boolean result = googlePay.process(amount);
		if(result) {
			return 1;
		}
		return 0;
	}
	
	

}
