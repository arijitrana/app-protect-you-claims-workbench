package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.UserDetailsDto;
import com.protectyou.claimsworkbench.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@ControllerTest
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private UserService userService;

    @Test
    void loggedInUserIsReturnedWithoutPassword() throws Exception {
        when(userService.getUserDetails()).thenReturn(UserDetailsDto.builder().id(1L).email("mei@example.com")
                .firstName("Mei").lastName("Tan").role("ADJUSTER").build());

        mockMvc.perform(get("/api/v1/user-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("mei@example.com"))
                .andExpect(jsonPath("$.role").value("ADJUSTER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @WithAnonymousUser
    void loginIsRequired() throws Exception {
        mockMvc.perform(get("/api/v1/user-details")).andExpect(status().isUnauthorized());
        verifyNoInteractions(userService);
    }
}
