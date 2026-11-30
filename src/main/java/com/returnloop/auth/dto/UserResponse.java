package com.returnloop.auth.dto;

import com.returnloop.notification.NotificationChannel;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String role,
        NotificationChannel notificationChannel,
        Long partnerId,
        LocalDateTime createdAt
) {
}
