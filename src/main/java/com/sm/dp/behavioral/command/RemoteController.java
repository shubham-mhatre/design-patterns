package com.sm.dp.behavioral.command;

public class RemoteController {

	private Command commond;
	
	public void setCommand(Command commond) {
		this.commond=commond;
	}
	
	public void pressButton() {
		if(commond !=null) {
			commond.execute();
		}
	}
}
