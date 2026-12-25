package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.dto.UserDetailsDto;
import com.protectyou.claimsworkbench.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/user-details")
    public UserDetailsDto getUserDetails() {
        return userService.getUserDetails();
    }
}
