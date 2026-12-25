package com.protectyou.claimsworkbench.service;

import com.protectyou.claimsworkbench.dto.UserDetailsDto;
import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.enums.UserRole;
import com.protectyou.claimsworkbench.respository.UserRepository;
import com.protectyou.claimsworkbench.util.UserInfoUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserInfoUtil userInfoUtil;
    @InjectMocks
    private UserService userService;

    @Test
    void detailsOfTheLoggedInUserAreReturned() {
        when(userInfoUtil.getUserEmail()).thenReturn("mei@example.com");
        when(userRepository.findByEmailIgnoreCase("mei@example.com")).thenReturn(Optional.of(User.builder()
                .id(1L).email("mei@example.com").password("hash").firstName("Mei").lastName("Tan")
                .role(UserRole.ADJUSTER).build()));

        UserDetailsDto details = userService.getUserDetails();

        assertThat(details.getId()).isEqualTo(1);
        assertThat(details.getEmail()).isEqualTo("mei@example.com");
        assertThat(details.getFirstName()).isEqualTo("Mei");
        assertThat(details.getLastName()).isEqualTo("Tan");
        assertThat(details.getRole()).isEqualTo("ADJUSTER");
    }

    @Test
    void userRemovedAfterLoginIsReported() {
        when(userInfoUtil.getUserEmail()).thenReturn("gone@example.com");
        when(userRepository.findByEmailIgnoreCase("gone@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserDetails()).hasMessage("User not found");
    }
}
