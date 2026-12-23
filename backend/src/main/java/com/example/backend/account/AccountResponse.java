package com.example.backend.account;

public record AccountResponse(Long id, String email)
{
    public static AccountResponse from(AppUser user)
    {
        return new AccountResponse(user.getId(), user.getEmail());
    }
}
