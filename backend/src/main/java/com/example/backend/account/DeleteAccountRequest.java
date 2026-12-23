package com.example.backend.account;

import jakarta.validation.constraints.NotNull;

// Asks for the password again, so nobody can delete the account from a computer left logged in
public record DeleteAccountRequest(
        @NotNull(message = "Enter your password")
        String password) {}
