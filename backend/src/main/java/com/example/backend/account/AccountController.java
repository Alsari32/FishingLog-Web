package com.example.backend.account;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

// Logging in and out isn't here, because Spring Security answers /login and /logout itself
@RestController
public class AccountController
{
    private final AccountService service;

    public AccountController(AccountService service)
    {
        this.service = service;
    }

    @PostMapping("/register")
    public AccountResponse register(@Valid @RequestBody RegisterRequest request)
    {
        return service.register(request);
    }

    // Says who is logged in
    @GetMapping("/me")
    public AccountResponse me(Principal principal)
    {
        return service.getAccount(principal.getName());
    }
}
