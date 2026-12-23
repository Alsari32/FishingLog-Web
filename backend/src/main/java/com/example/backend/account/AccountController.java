package com.example.backend.account;

import com.example.backend.trip.TripService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

// Logging in and out isn't here, because Spring Security answers /login and /logout itself
@RestController
public class AccountController
{
    private final AccountService service;
    private final TripService tripService;

    public AccountController(AccountService service, TripService tripService)
    {
        this.service = service;
        this.tripService = tripService;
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

    // The header makes the browser save the answer as a file
    @GetMapping("/me/export")
    public ResponseEntity<AccountExport> export(Principal principal)
    {
        String email = principal.getName();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"fishinglog.json\"")
                .body(new AccountExport(email, tripService.getTrips(email)));
    }

    @PostMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest request, Principal principal,
                               HttpSession session)
    {
        service.changePassword(principal.getName(), request, session.getId());
    }

    @PostMapping("/me/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Valid @RequestBody DeleteAccountRequest request, Principal principal, HttpSession session)
    {
        service.delete(principal.getName(), request.password());
        session.invalidate();
    }
}
