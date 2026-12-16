package com.dpt.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeRequests()
                .antMatchers("/", "/home", "/login", "/register",
                        "/css/**", "/js/**", "/images/**").permitAll()
                .anyRequest().permitAll()
            .and()
            .csrf();

        // CSRF protection remains enabled for POST requests.
        // Custom session authentication is enforced by SessionController.

        return http.build();
    }
}
