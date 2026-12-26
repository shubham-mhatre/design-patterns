package com.sm.dp.behavioral.chainofresponsibility;

public class Main {

	public static void main(String[] args) {
		 	LeaveApprover manager = new Manager();
		 	LeaveApprover seniorManager = new SeniorManager();
		 	LeaveApprover director = new Director();
		 	
		 	manager.setNextApprover(seniorManager);
		 	seniorManager.setNextApprover(director);
		 	
		 	manager.approveLeave(1);
		 	System.out.println("--------------------------");
		 	manager.approveLeave(4);
		 	System.out.println("--------------------------");
		 	manager.approveLeave(8);
		 	System.out.println("--------------------------");
		 	manager.approveLeave(13);
		 	

	}

}
