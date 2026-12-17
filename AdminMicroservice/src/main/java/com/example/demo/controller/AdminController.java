package com.example.demo.controller;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.AdminModel;
import com.example.demo.service.AdminService;
import com.example.demo.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AdminService adminService;

    public AdminController(AuthenticationManager authenticationManager, JwtService jwtService, AdminService adminService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.adminService = adminService;
    }

    @PostMapping("/admin-login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(userDetails);

            // Update last login
            adminService.updateLastLogin(loginRequest.getEmail());

            // Get admin details
            AdminModel admin = adminService.getAdminByEmail(loginRequest.getEmail()).orElseThrow();

            LoginResponse response = new LoginResponse(
                    token,
                    admin.getEmail(),
                    admin.getRole(),
                    "Login successful"
            );

            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error during admin login", e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "An error occurred while logging in");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Authorization token is required"));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authorization);

        try {
            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.exchange(
                    "http://localhost:8082/api/user/all",
                    org.springframework.http.HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Object.class);
        } catch (RestClientException e) {
            logger.error("Unable to retrieve users from user service", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Unable to retrieve users"));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Principal principal) {
        String email = principal.getName();
        AdminModel admin = adminService.getAdminByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", admin.getId());
        profile.put("firstName", admin.getFirstName());
        profile.put("lastName", admin.getLastName());
        profile.put("email", admin.getEmail());
        profile.put("role", admin.getRole());
        profile.put("isActive", admin.getIsActive());
        profile.put("createdAt", admin.getCreatedAt());
        profile.put("lastLogin", admin.getLastLogin());
        
        return ResponseEntity.ok(profile);
    }
}
