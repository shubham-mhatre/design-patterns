package com.sm.dp.behavioral.chainofresponsibility;

public class SeniorManager extends LeaveApprover{

	@Override
	public void approveLeave(int days) {
		if(days < 5) {
			System.out.println("senior approve leave of " + days + " days");
		}else {
			System.out.println("senior manager could not approve the leaves. "
					+ "passing to next handler");
			forwardRequest(days);
		}
		
	}

}
