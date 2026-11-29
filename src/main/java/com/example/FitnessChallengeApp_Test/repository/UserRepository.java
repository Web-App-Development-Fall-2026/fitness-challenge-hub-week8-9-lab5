
package com.example.FitnessChallengeApp_Test.repository;

import com.example.FitnessChallengeApp_Test.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// Inderjeet Singh Gharu
// CPAN-228 - Lab 5 & 6

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
