
package com.example.FitnessChallengeApp_Test.repository;

import com.example.FitnessChallengeApp_Test.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Handles database operations for registered users.
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user using their username during login.
    Optional<User> findByUsername(String username);

    // Checks whether a username is already registered.
    boolean existsByUsername(String username);
}
