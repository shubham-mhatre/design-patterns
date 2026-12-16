package com.sm.dp.behavioral.observer;

public interface Subject {

	void subscribe(Observer sub);

	void unsubscribe(Observer sub);

	void notifySubscribers(String title);

}