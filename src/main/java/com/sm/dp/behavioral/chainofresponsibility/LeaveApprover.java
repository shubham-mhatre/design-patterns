package com.sm.dp.behavioral.chainofresponsibility;

public abstract class LeaveApprover {
	
	protected LeaveApprover next;
	public void setNextApprover(LeaveApprover next) {
		this.next=next;
	}
	
	protected void forwardRequest(int days) {
        if (next != null) {
            next.approveLeave(days);
        } else {
            System.out.println("No approver available. Leave rejected.");
        }
    }

	public abstract void approveLeave(int days);
}
