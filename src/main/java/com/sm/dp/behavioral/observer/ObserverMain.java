package com.sm.dp.behavioral.observer;

public class ObserverMain {

	public static void main(String[] args) {
		Channel yt1 = new Channel("shubham-gaming");
		
		Observer  sub1=new Subscriber("Aai");
		Observer  sub2=new Subscriber("shubhangi");
		Observer  sub3=new Subscriber("sachin");
		Observer  sub4=new Subscriber("sanmesh");
		Observer  sub5=new Subscriber("pawan");
		
		yt1.subscribe(sub1);
		yt1.subscribe(sub2);
		yt1.subscribe(sub3);
		yt1.subscribe(sub4);
		yt1.subscribe(sub5);
		
		yt1.uploadVideo("GTA-6 Gameplay");
		
		
		yt1.unsubscribe(sub3);

        System.out.println("\nAfter unsubscribing sachin:");

        yt1.uploadVideo("GTA-6 Mission 2");

	}

}
