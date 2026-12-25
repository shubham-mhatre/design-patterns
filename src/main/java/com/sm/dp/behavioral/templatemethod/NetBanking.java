package com.sm.dp.behavioral.templatemethod;

public class NetBanking extends PaymentProcessor{

	@Override
	protected void process() {
		System.out.println("processing payment using NetBanking");
		
	}

	
}
