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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Vercel adds a secret header to every request it passes on. Without it, someone is calling the
// backend directly, where they could make up a new address each time to get around the rate limits.
// On your own computer there is no secret, and this lets everything through
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ProxySecretFilter extends OncePerRequestFilter
{
    private final byte[] secret;
    private final RequestRefuser refuser;

    public ProxySecretFilter(@Value("${proxy-secret}") String secret, RequestRefuser refuser)
    {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.refuser = refuser;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException
    {
        String sent = request.getHeader("X-Proxy-Secret");
        byte[] sentBytes = sent == null ? new byte[0] : sent.getBytes(StandardCharsets.UTF_8);

        // isEqual always takes the same time, so nobody can guess the secret letter by letter
        if (secret.length > 0 && !MessageDigest.isEqual(secret, sentBytes))
        {
            refuser.refuse(response, HttpStatus.FORBIDDEN, "Open the website instead");
            return;
        }
        chain.doFilter(request, response);
    }
}
