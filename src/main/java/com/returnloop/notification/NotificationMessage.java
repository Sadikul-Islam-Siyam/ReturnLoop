package com.returnloop.notification;

public record NotificationMessage(Long userId, String recipient, String subject, String body) {
}
