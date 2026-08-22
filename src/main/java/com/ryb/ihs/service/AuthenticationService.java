package com.ryb.ihs.service;

import com.ryb.ihs.dto.LoginRequest;
import com.ryb.ihs.dto.LoginResponse;
import com.ryb.ihs.dto.RegistrationRequest;
import com.ryb.ihs.model.User;
import com.ryb.ihs.model.UserRole;
import com.ryb.ihs.repository.UserRepository;
import com.ryb.ihs.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    public User register(RegistrationRequest request) {
        // Validate input
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.getEmail() == null || request.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (request.getRole() == null || request.getRole().isEmpty()) {
            throw new IllegalArgumentException("Role is required");
        }
        
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Parse role
        UserRole role;
        try {
            role = UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role. Must be WORKER or APPLICANT");
        }
        
        // Create new user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .isActive(true)
                .build();
        
        return userRepository.save(user);
    }
    
    public LoginResponse login(LoginRequest request) {
        // Validate input
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (request.getRole() == null || request.getRole().isEmpty()) {
            throw new IllegalArgumentException("Role is required");
        }
        
        // Parse role
        UserRole role;
        try {
            role = UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role. Must be WORKER or APPLICANT");
        }
        
        // Find user by username and role
        Optional<User> userOptional = userRepository.findByUsernameAndRole(request.getUsername(), role);
        
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Invalid username or role");
        }
        
        User user = userOptional.get();
        
        // Check if user is active
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("User account is deactivated");
        }
        
        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        // Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole().toString());
        
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .token(token)
                .message("Login successful")
                .build();
    }
    
    public void logout(Long userId) {
        // In a stateless JWT system, logout is handled on the client side by removing the token
        // However, we can implement token blacklisting here if needed in future
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
    }
    
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
