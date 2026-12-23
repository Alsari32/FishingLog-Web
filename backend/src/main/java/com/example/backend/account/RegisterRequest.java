package com.example.backend.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Enter a valid email")
        @Email(message = "Enter a valid email")
        @Size(max = 254, message = "Email is too long")
        String email,

        @NotNull(message = "Password needs at least 8 characters")
        @Size(min = 8, message = "Password needs at least 8 characters")
        String password)
{
    // Extra spaces and capital letters don't make a different email
    public RegisterRequest
    {
        if (email != null)
        {
            email = email.strip().toLowerCase();
        }
    }
}
