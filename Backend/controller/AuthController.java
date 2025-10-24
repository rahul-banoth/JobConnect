package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // -------------------- Register --------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Set role
        User.Role role = User.Role.valueOf(request.getRole().toUpperCase());
        user.setRole(role);

        // Set status & companyName
        if (role == User.Role.EMPLOYER) {
            user.setStatus(User.Status.PENDING); // EMPLOYER waits for admin approval
            user.setCompanyName(request.getCompanyName());
            userRepository.save(user);
            return ResponseEntity.ok("Role: EMPLOYER registered successfully. Waiting for admin approval.");
        } else if (role == User.Role.JOBSEEKER) {
            user.setStatus(User.Status.APPROVED); // JOBSEEKER auto-approved
            userRepository.save(user);

            // Generate "never-expiring" token for JOBSEEKER
            String token = jwtUtil.generateNeverExpireToken(user.getEmail(), user.getRole().name());

            return ResponseEntity.ok(new RegisterResponse("Role: JOBSEEKER registered successfully", token));
        }

        return ResponseEntity.ok("User registered successfully");
    }

    // -------------------- Login --------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Authenticate credentials
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check status for EMPLOYER
        if (user.getRole() == User.Role.EMPLOYER) {
            if (user.getStatus() == User.Status.PENDING) {
                return ResponseEntity.status(403).body("Registration waiting for admin approval");
            } else if (user.getStatus() == User.Status.REJECTED) {
                return ResponseEntity.status(403)
                        .body("Registration rejected by admin. Reason: " + user.getRejectionReason());
            }
        }

        // Generate token
        String token;
        if (user.getRole() == User.Role.JOBSEEKER) {
            // JOBSEEKER gets never-expiring token
            token = jwtUtil.generateNeverExpireToken(user.getEmail(), user.getRole().name());
        } else {
            // EMPLOYER/admin gets normal token
            token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        }

        return ResponseEntity.ok(new LoginResponse(user.getName(), user.getRole().name(), token));
    }

    // -------------------- DTO Classes --------------------
    public static class RegisterRequest {
        private String name;
        private String email;
        private String password;
        private String role;
        private String companyName;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterResponse {
        private String message;
        private String token;

        public RegisterResponse(String message, String token) {
            this.message = message;
            this.token = token;
        }

        public String getMessage() { return message; }
        public String getToken() { return token; }
    }

    public static class LoginResponse {
        private String name;
        private String role;
        private String token;

        public LoginResponse(String name, String role, String token) {
            this.name = name;
            this.role = role;
            this.token = token;
        }

        public String getName() { return name; }
        public String getRole() { return role; }
        public String getToken() { return token; }
    }
}
