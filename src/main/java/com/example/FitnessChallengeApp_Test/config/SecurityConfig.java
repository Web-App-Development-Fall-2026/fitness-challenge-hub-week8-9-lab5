
package com.example.FitnessChallengeApp_Test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Configures authentication and role-based access for FitSquad Hub.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Encrypts passwords before saving them in the database.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Defines which users can access each application page.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Allow everyone to access login, registration, and static files.
                        .requestMatchers("/login", "/register", "/css/**", "/js/**")
                        .permitAll()

                        // Only coaches and administrators can create challenges.
                        .requestMatchers("/create-challenge")
                        .hasAnyRole("COACH", "ADMIN")

                        // Only administrators can create coaches or access H2.
                        .requestMatchers("/create-coach", "/h2-console/**")
                        .hasRole("ADMIN")

                        // All remaining pages require authentication.
                        .anyRequest().authenticated()
                )

                // Uses our custom login page.
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/challenges", true)
                        .permitAll()
                )

                // Handles user logout.
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                // Allows the H2 console to display inside a frame.
                .headers(headers -> headers
                        .frameOptions(frame -> frame.disable())
                )

                // Disables CSRF protection only for the H2 console.
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                );

        return http.build();
    }
}
