package com.protectyou.claimsworkbench.security;

import com.protectyou.claimsworkbench.dto.ResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

import static org.springframework.http.MediaType.APPLICATION_JSON;

public class RestLogoutSuccessHandler implements LogoutSuccessHandler {
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException {
        ResponseDto<String> responseDto =
                ResponseDto.<String>builder()
                        .message("Logout Success")
                        .response("You have successfully logged out!")
                        .build();
        response.setContentType(APPLICATION_JSON.toString());
        response.getWriter().write(new ObjectMapper().writeValueAsString(responseDto));
    }
}
