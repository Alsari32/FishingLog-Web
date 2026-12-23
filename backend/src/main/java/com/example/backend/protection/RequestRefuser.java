package com.example.backend.protection;

import com.example.backend.common.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

// Filters run before the controllers, so ApiExceptionHandler can't answer for them.
// This sends the same kind of answer
@Component
public class RequestRefuser
{
    private final JsonMapper jsonMapper;

    public RequestRefuser(JsonMapper jsonMapper)
    {
        this.jsonMapper = jsonMapper;
    }

    public void refuse(HttpServletResponse response, HttpStatus status, String message) throws IOException
    {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8);
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(jsonMapper.writeValueAsString(new ErrorResponse(message, Map.of())));
    }
}
