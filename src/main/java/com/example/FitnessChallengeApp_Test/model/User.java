
package com.example.FitnessChallengeApp_Test.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Represents a registered user in the FitSquad Hub application.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "USERS")
public class User {

    // Automatically generated user ID.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Each user must have a unique username.
    @NotBlank(message = "Username is required")
    @Column(nullable = false, unique = true)
    private String username;

    // Stores the encoded password, not the plain-text password.
    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password;

    // Stores the user's role: USER, COACH, or ADMIN.
    @Column(nullable = false)
    private String role;
}
