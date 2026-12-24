package com.protectyou.claimsworkbench.security;

import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.token.Sha512DigestUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RestAuthenticationProvider implements AuthenticationProvider {
    private final UserRepository userRepository;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = authentication.getName();
        if (!StringUtils.hasText(email)) {
            throw new BadCredentialsException("Email is empty");
        }
        Object password = authentication.getCredentials();
        if (Objects.isNull(password) || !StringUtils.hasText(password.toString())) {
            throw new BadCredentialsException("Password is empty");
        }
        String passwordHash = Sha512DigestUtils.shaHex(password.toString());
        Optional<User> user = userRepository.findByEmailIgnoreCase(email);
        if (user.isEmpty() || !user.get().getPassword().equals(passwordHash)) {
            throw new BadCredentialsException("Invalid Email or Password");
        } else if (user.get().getActiveFlag().equals(Boolean.FALSE)) {
            throw new LockedException("Your account is deactivated. Please contact the system administrator.");
        } else {
            Set<GrantedAuthority> authorities = Set.of(new SimpleGrantedAuthority(user.get().getRole().name()));
            return new UsernamePasswordAuthenticationToken(email, passwordHash, authorities);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
