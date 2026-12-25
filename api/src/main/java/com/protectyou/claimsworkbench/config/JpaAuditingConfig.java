package com.protectyou.claimsworkbench.config;

import com.protectyou.claimsworkbench.entity.User;
import com.protectyou.claimsworkbench.respository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    /**
     * Fills created_by and updated_by with the logged-in user
     */
    @Bean
    public AuditorAware<User> auditorAware(UserRepository userRepository) {
        return () -> Optional.ofNullable(SecurityContextHolder
                        .getContext()
                        .getAuthentication())
                .map(Authentication::getName)
                .flatMap(userRepository::findAuditorByEmailIgnoreCase);
    }
}
