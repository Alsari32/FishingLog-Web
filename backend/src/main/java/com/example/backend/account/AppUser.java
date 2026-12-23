package com.example.backend.account;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_users")
public class AppUser
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    // Never the real password, only a scrambled version that can't be turned back
    private String passwordHash;

    // JPA needs an empty constructor to build a user from a database row
    protected AppUser() {}

    public AppUser(String email, String passwordHash)
    {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
