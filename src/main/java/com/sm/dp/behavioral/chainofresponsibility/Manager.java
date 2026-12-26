package com.sm.dp.behavioral.chainofresponsibility;

public class Manager extends LeaveApprover {

	@Override
	public void approveLeave(int days) {
		if (days < 2) {
			System.out.println("manager approve leave of " + days + " days");
		} else {
			System.out.println("manager could not approve the leaves. "
					+ "passing to next handler");
			forwardRequest(days);
		}

	}

}
