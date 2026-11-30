package com.returnloop.auth.dto;

import com.returnloop.notification.NotificationChannel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 20) String phone,
        @NotBlank @Pattern(regexp = "BUYER|SELLER") String role,
        @Size(max = 100) String businessName,
        String address,
        NotificationChannel notificationChannel
) {
}
