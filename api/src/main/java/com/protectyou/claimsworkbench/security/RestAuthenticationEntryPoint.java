package com.protectyou.claimsworkbench.security;

import com.protectyou.claimsworkbench.dto.ExceptionResponseDto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static org.springframework.http.MediaType.APPLICATION_JSON;

public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        ExceptionResponseDto<String> responseDto =
                ExceptionResponseDto.<String>builder()
                        .error("Authentication Required")
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now(ZoneId.systemDefault()))
                        .build();
        response.setStatus(HTTP_UNAUTHORIZED);
        response.setContentType(APPLICATION_JSON.toString());
        response.getWriter().write(new ObjectMapper().writeValueAsString(responseDto));
    }
}
