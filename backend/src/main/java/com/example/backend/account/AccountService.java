package com.example.backend.account;

import com.example.backend.common.InvalidFieldException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AccountService
{
    // BCrypt, which scrambles the passwords, can't take more than this
    private static final int MAX_PASSWORD_BYTES = 72;

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository repository, PasswordEncoder passwordEncoder)
    {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public AccountResponse register(RegisterRequest request)
    {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES)
        {
            throw new InvalidFieldException("password", "Password is too long");
        }

        AppUser user = new AppUser(request.email(), passwordEncoder.encode(request.password()));
        try
        {
            return AccountResponse.from(repository.saveAndFlush(user));
        }
        catch (DataIntegrityViolationException e)
        {
            // The database allows each email only once
            throw new InvalidFieldException("email", "This email already has an account");
        }
    }

    public AccountResponse getAccount(String email)
    {
        return AccountResponse.from(repository.findByEmail(email).orElseThrow());
    }
}
