package com.enset.exammanagement.config;

import com.enset.exammanagement.model.Role;
import com.enset.exammanagement.model.UserAccount;
import com.enset.exammanagement.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner usersInitializer(UserAccountRepository userRepository) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(UserAccount.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build());
            }
            if (!userRepository.existsByUsername("teacher")) {
                userRepository.save(UserAccount.builder()
                        .username("teacher")
                        .password(passwordEncoder.encode("teacher123"))
                        .role(Role.TEACHER)
                        .build());
            }
        };
    }
}
