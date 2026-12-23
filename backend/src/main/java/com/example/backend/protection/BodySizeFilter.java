package com.example.backend.protection;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Refuses huge requests, which could use up the server's memory.
// The biggest trip the site can save is far below the limit
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 30)
public class BodySizeFilter extends OncePerRequestFilter
{
    static final int MAX_BYTES = 100_000;

    private final RequestRefuser refuser;

    public BodySizeFilter(RequestRefuser refuser)
    {
        this.refuser = refuser;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException
    {
        if (request.getContentLengthLong() > MAX_BYTES)
        {
            refuser.refuse(response, HttpStatus.CONTENT_TOO_LARGE, "That is too much to send at once");
            return;
        }

        // A request can also leave out its size, so count while reading. Forms have Tomcat's own limit
        boolean sizeIsUnknown = request.getContentLengthLong() < 0;
        chain.doFilter(sizeIsUnknown ? new CountedRequest(request) : request, response);
    }

    private static class CountedRequest extends HttpServletRequestWrapper
    {
        private ServletInputStream stream;

        CountedRequest(HttpServletRequest request)
        {
            super(request);
        }

        @Override
        public ServletInputStream getInputStream() throws IOException
        {
            if (stream == null) stream = new CountedStream(super.getInputStream());
            return stream;
        }
    }

    private static class CountedStream extends ServletInputStream
    {
        private final ServletInputStream stream;
        private int count;

        CountedStream(ServletInputStream stream)
        {
            this.stream = stream;
        }

        @Override
        public int read() throws IOException
        {
            int next = stream.read();
            if (next >= 0 && ++count > MAX_BYTES) throw new IOException("The request is too big");
            return next;
        }

        @Override
        public boolean isFinished() { return stream.isFinished(); }

        @Override
        public boolean isReady() { return stream.isReady(); }

        @Override
        public void setReadListener(ReadListener listener) { stream.setReadListener(listener); }
    }
}
