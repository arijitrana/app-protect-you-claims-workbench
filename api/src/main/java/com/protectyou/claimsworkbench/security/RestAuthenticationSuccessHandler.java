package com.protectyou.claimsworkbench.security;

import com.protectyou.claimsworkbench.dto.ResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.springframework.http.MediaType.APPLICATION_JSON;

public class RestAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        ResponseDto<Set<String>> responseDto =
                ResponseDto.<Set<String>>builder()
                        .message("Authentication Success")
                        // Set of authorities will be returned in the response
                        .response(authentication.getAuthorities()
                                .stream()
                                .map(String::valueOf)
                                .collect(Collectors.toCollection(TreeSet::new)))
                        .build();
        response.setContentType(APPLICATION_JSON.toString());
        response.getWriter().write(new ObjectMapper().writeValueAsString(responseDto));
    }
}
