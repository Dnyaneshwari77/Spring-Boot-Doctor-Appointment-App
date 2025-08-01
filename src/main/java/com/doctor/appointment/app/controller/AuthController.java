package com.doctor.appointment.app.controller;

import com.doctor.appointment.app.DTO.AuthRequest;
import com.doctor.appointment.app.DTO.AuthResponse;
import com.doctor.appointment.app.DTO.RegisterRequest;
import com.doctor.appointment.app.model.Role;
import com.doctor.appointment.app.model.User;
import com.doctor.appointment.app.repository.UserRepository;
import com.doctor.appointment.app.services.CustomUserDetailsService;
import com.doctor.appointment.app.services.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(request.getUsername());

        if (!passwordEncoder.matches(request.getPassword(), userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Check if user/email already exists
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("Error: Email is already in use!");
            }

            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.badRequest().body("Error: Username is already taken!");
            }

            String role = (request.getRole() != null && !request.getRole().isEmpty())
                    ? request.getRole().toUpperCase()
                    : "USER";

            // Create new user
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setEmail(request.getEmail());
           user.setRole(Role.valueOf(role));
            userRepository.save(user);

            return ResponseEntity.ok("User Registered Successfully");

        } catch (Exception e) {
            // Catch and return general errors
            return ResponseEntity.internalServerError().body("An error occurred: " + e.getMessage());
        }
    }

}
