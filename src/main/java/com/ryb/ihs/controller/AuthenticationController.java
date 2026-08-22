package com.ryb.ihs.controller;

import com.ryb.ihs.dto.ApiResponse;
import com.ryb.ihs.dto.LoginRequest;
import com.ryb.ihs.dto.LoginResponse;
import com.ryb.ihs.dto.RegistrationRequest;
import com.ryb.ihs.model.User;
import com.ryb.ihs.security.JwtTokenProvider;
import com.ryb.ihs.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    private final JwtTokenProvider jwtTokenProvider;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@RequestBody RegistrationRequest request) {
        try {
            User user = authenticationService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    ApiResponse.builder()
                            .success(true)
                            .message("Registration successful. Please login with your credentials.")
                            .data(user)
                            .build()
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse loginResponse = authenticationService.login(request);
            return ResponseEntity.ok(
                    ApiResponse.builder()
                            .success(true)
                            .message("Login successful")
                            .data(loginResponse)
                            .build()
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || token.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                        ApiResponse.builder()
                                .success(false)
                                .message("Token is required")
                                .build()
                );
            }
            
            // Extract token from Bearer format
            String jwtToken = token;
            if (token.startsWith("Bearer ")) {
                jwtToken = token.substring(7);
            }
            
            if (!jwtTokenProvider.validateToken(jwtToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        ApiResponse.builder()
                                .success(false)
                                .message("Invalid token")
                                .build()
                );
            }
            
            Long userId = jwtTokenProvider.getUserIdFromToken(jwtToken);
            authenticationService.logout(userId);
            
            return ResponseEntity.ok(
                    ApiResponse.builder()
                            .success(true)
                            .message("Logout successful")
                            .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.builder()
                            .success(false)
                            .message("Token validation failed: " + e.getMessage())
                            .build()
            );
        }
    }
    
    @GetMapping("/validate-token")
    public ResponseEntity<ApiResponse> validateToken(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || token.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                        ApiResponse.builder()
                                .success(false)
                                .message("Token is required")
                                .build()
                );
            }
            
            String jwtToken = token.startsWith("Bearer ") ? token.substring(7) : token;
            
            if (!jwtTokenProvider.validateToken(jwtToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        ApiResponse.builder()
                                .success(false)
                                .message("Invalid or expired token")
                                .build()
                );
            }
            
            Long userId = jwtTokenProvider.getUserIdFromToken(jwtToken);
            String username = jwtTokenProvider.getUsernameFromToken(jwtToken);
            String role = jwtTokenProvider.getRoleFromToken(jwtToken);
            
            return ResponseEntity.ok(
                    ApiResponse.builder()
                            .success(true)
                            .message("Token is valid")
                            .data(ApiResponse.builder()
                                    .success(true)
                                    .message("userId: " + userId + ", username: " + username + ", role: " + role)
                                    .build())
                            .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    ApiResponse.builder()
                            .success(false)
                            .message("Token validation failed: " + e.getMessage())
                            .build()
            );
        }
    }
}
