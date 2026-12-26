package com.sm.dp.behavioral.chainofresponsibility;

public class Director extends LeaveApprover{


	@Override
	public void approveLeave(int days) {
		if(days < 10) {
			System.out.println("Director approves leave of " + days + " days");
		}else {
			System.out.println("Leaves of "+ days+" could not be approve. rejected");
		}
		
	}
}
