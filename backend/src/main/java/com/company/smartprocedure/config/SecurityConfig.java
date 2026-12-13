package com.company.smartprocedure.config;

import com.company.smartprocedure.security.JwtAuthenticationFilter;
import com.company.smartprocedure.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Enregistre le filtre d'authentification JWT (mode local uniquement). */
@Configuration
@Profile("!prod")
public class SecurityConfig {

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService) {
        return new JwtAuthenticationFilter(jwtService);
    }
}
