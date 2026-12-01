
package com.example.FitnessChallengeApp_Test.config;

import com.example.FitnessChallengeApp_Test.model.User;
import com.example.FitnessChallengeApp_Test.repository.UserRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Creates the default administrator account when the application starts.
@Component
public class DataLoader implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection provides access to the repository and password encoder.
    public DataLoader(UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        // Create the admin account only if it does not already exist.
        if (!userRepository.existsByUsername("admin")) {

            User admin = new User();

            admin.setUsername("admin");

            // Always store the encoded password, never plain text.
            admin.setPassword(passwordEncoder.encode("admin123"));

            admin.setRole("ADMIN");

            userRepository.save(admin);
        }
    }
}
