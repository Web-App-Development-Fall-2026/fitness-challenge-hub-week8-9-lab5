
package com.example.FitnessChallengeApp_Test.controller;

import com.example.FitnessChallengeApp_Test.model.User;
import com.example.FitnessChallengeApp_Test.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

// Handles login and registration page requests.
@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection gives this controller access to the repository and encoder.
    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Displays the custom login page.
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Displays the registration page.
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // Registers a new user and saves their encrypted password.
    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute User user,
            @RequestParam(defaultValue = "false") boolean registerAsCoach,
            Model model) {

        // Prevents users from registering with an existing username.
        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username is already taken.");
            return "register";
        }

        // Encrypts the password before saving it.
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Public registration can only create USER or COACH accounts.
        user.setRole(registerAsCoach ? "COACH" : "USER");

        userRepository.save(user);

        return "redirect:/login?registered";
    }
}
