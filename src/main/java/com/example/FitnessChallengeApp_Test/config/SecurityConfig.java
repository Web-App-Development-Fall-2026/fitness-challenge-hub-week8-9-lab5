
package com.example.FitnessChallengeApp_Test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

// Inderjeet Singh Gharu
// CPAN-228 - Lab 5 & 6

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public pages
                        .requestMatchers(
                                "/login",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico")
                        .permitAll()

                        // Coach and Admin access
                        .requestMatchers("/create-challenge")
                        .hasAnyRole("COACH", "ADMIN")

                        // Admin-only access
                        .requestMatchers(
                                "/create-coach",
                                "/h2-console/**")
                        .hasRole("ADMIN")

                        // All other pages require authentication
                        .anyRequest().authenticated())

                // Custom login configuration
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/challenges", true)
                        .failureUrl("/login?error")
                        .permitAll())

                // Logout configuration
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())

                // H2 console compatibility
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**"))

                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable()));

        return http.build();
    }
}
