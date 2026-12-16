package com.sm.dp.behavioral.observer;

import java.util.ArrayList;
import java.util.List;

public class Channel implements Subject {

    private String name;

    private List<Observer> observers = new ArrayList<>();

    public Channel(String name) {
        this.name = name;
    }

    @Override
    public void subscribe(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifySubscribers(String title) {
        for (Observer observer : observers) {
            observer.update(title);
        }
    }

    public void uploadVideo(String title) {
        System.out.println(name + " uploaded a new video: " + title);

        notifySubscribers(title);
    }
}