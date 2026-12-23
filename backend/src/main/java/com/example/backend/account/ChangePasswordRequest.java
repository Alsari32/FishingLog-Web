package com.example.backend.account;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotNull(message = "Enter your current password")
        String currentPassword,

        @NotNull(message = "Password needs at least 8 characters")
        @Size(min = 8, message = "Password needs at least 8 characters")
        String newPassword) {}
