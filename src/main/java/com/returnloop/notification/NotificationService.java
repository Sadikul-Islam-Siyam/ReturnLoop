package com.returnloop.notification;

public interface NotificationService {

    NotificationChannel channel();

    void send(NotificationMessage message);
}
