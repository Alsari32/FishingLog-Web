package com.example.backend.protection;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.time.InstantSource;
import java.util.HexFormat;
import java.util.Objects;

// Stops one visitor from sending too many requests, and from guessing passwords.
// It runs before the login check, so refused requests never reach the database
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RateLimitFilter extends OncePerRequestFilter
{
    private static final int MAX_EMAIL_LENGTH = 254;

    private final RateLimiter requests = limiter(300, Duration.ofMinutes(1));
    private final RateLimiter newAccounts = limiter(20, Duration.ofHours(1));
    private final RateLimiter searches = limiter(30, Duration.ofMinutes(5));
    private final RateLimiter loginsFromOneAddress = limiter(20, Duration.ofMinutes(15));

    // Also stops many computers that work together on one account
    private final RateLimiter loginsToOneAccount = limiter(20, Duration.ofMinutes(15));

    private final boolean enabled;
    private final RequestRefuser refuser;

    public RateLimitFilter(@Value("${rate-limit.enabled}") boolean enabled, RequestRefuser refuser)
    {
        this.enabled = enabled;
        this.refuser = refuser;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        return !enabled;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException
    {
        String address = shortenAddress(request.getRemoteAddr());
        RateLimiter reached = findReachedLimit(request, address);
        if (reached != null)
        {
            response.setHeader("Retry-After", String.valueOf(reached.getWindow().toSeconds()));
            refuser.refuse(response, HttpStatus.TOO_MANY_REQUESTS,
                    "Too many tries. Wait " + inWords(reached.getWindow()) + " and try again");
            return;
        }
        chain.doFilter(request, response);
    }

    // The limit that this request goes over, or null when it can go on
    private RateLimiter findReachedLimit(HttpServletRequest request, String address)
    {
        if (!requests.allow(address)) return requests;

        // These two parts are already decoded, so writing /login as /%6Cogin doesn't get around the limit
        String path = request.getServletPath() + Objects.requireNonNullElse(request.getPathInfo(), "");
        String action = request.getMethod() + " " + path;
        switch (action)
        {
            case "POST /register":
                if (!newAccounts.allow(address)) return newAccounts;
                break;
            case "GET /places":
                if (!searches.allow(address)) return searches;
                break;
            case "POST /login":
                if (!loginsFromOneAddress.allow(address)) return loginsFromOneAddress;
                if (!loginsToOneAccount.allow(readEmail(request))) return loginsToOneAccount;
                break;
            case "POST /me/password", "POST /me/delete":
                // These ask for the password too, so they count as logins
                if (!loginsFromOneAddress.allow(address)) return loginsFromOneAddress;
                break;
            default:
                break;
        }
        return null;
    }

    private static String readEmail(HttpServletRequest request)
    {
        String email = request.getParameter("email");
        if (email == null) return "";
        email = email.strip().toLowerCase();
        return email.substring(0, Math.min(email.length(), MAX_EMAIL_LENGTH));
    }

    // One home gets a huge number of IPv6 addresses. They share the first four parts,
    // so those four count as one visitor
    static String shortenAddress(String address)
    {
        if (!address.contains(":")) return address;
        try
        {
            byte[] bytes = InetAddress.getByName(address).getAddress();
            return HexFormat.of().formatHex(bytes, 0, Math.min(bytes.length, 8));
        }
        catch (UnknownHostException exception)
        {
            return address;
        }
    }

    private static String inWords(Duration time)
    {
        long minutes = time.toMinutes();
        return minutes == 1 ? "a minute" : minutes == 60 ? "an hour" : minutes + " minutes";
    }

    private static RateLimiter limiter(int limit, Duration window)
    {
        return new RateLimiter(limit, window, InstantSource.system());
    }
}
