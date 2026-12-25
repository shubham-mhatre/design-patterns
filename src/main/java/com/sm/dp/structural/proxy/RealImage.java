package com.sm.dp.structural.proxy;

public class RealImage implements Image {

	private final String fileName;

	public RealImage(String fileName) {
		this.fileName = fileName;
		loadImage();
	}

	private void loadImage() {
		System.out.println("loading image file : " + fileName);

	}

	@Override
	public void display() {
		System.out.println("Displaying image file : " + fileName);

	}

}
