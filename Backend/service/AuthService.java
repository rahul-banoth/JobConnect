package com.twg.springboot.JobSearchApplication.service;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // ✅ Check password with BCrypt
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // ✅ Generate JWT with email and role
        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }
}
