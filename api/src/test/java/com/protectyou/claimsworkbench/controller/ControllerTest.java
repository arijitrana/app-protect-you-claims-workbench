package com.protectyou.claimsworkbench.controller;

import com.protectyou.claimsworkbench.config.SecurityConfig;
import com.protectyou.claimsworkbench.respository.UserRepository;
import com.protectyou.claimsworkbench.security.RestAuthenticationProvider;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Runs a controller test as a logged-in user, with the real security rules. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import({SecurityConfig.class, RestAuthenticationProvider.class})
@MockitoBean(types = UserRepository.class)
@WithMockUser("mei@example.com")
@interface ControllerTest {
}
