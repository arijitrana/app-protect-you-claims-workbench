package com.protectyou.claimsworkbench.security;

import com.protectyou.claimsworkbench.dto.ExceptionResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static java.net.HttpURLConnection.HTTP_FORBIDDEN;
import static org.springframework.http.MediaType.APPLICATION_JSON;

public class RestAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Authorization Required")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        response.setStatus(HTTP_FORBIDDEN);
        response.setContentType(APPLICATION_JSON.toString());
        response.getWriter().write(new ObjectMapper().writeValueAsString(responseDto));
    }
}
