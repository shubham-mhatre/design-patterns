package com.sm.dp.structural.proxy;

public class Main {

	public static void main(String[] args) {
		Image proxyImage = new ProxyImage("Avengers-cover-photo.jpg");
		
		proxyImage.display();
		
		proxyImage.display();

	}

}
