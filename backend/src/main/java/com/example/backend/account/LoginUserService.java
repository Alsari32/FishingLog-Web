package com.example.backend.account;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Spring Security calls this when someone logs in, then checks the password itself
@Service
public class LoginUserService implements UserDetailsService
{
    private final AppUserRepository repository;

    public LoginUserService(AppUserRepository repository)
    {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
    {
        AppUser user = repository.findByEmail(email.strip().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No account with this email"));

        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles("USER")
                .build();
    }
}
