package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.UserDetailsDto;
import com.protectyou.claimsworkbench.respository.UserRepository;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserInfoUtil userInfoUtil;

    public UserDetailsDto getUserDetails() {
        return userRepository
                .findByEmailIgnoreCase(userInfoUtil.getUserEmail())
                .map(user -> UserDetailsDto.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .role(user.getRole().name())
                        .build())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
