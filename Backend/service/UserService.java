package com.twg.springboot.JobSearchApplication.service;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.entity.Role;
import com.twg.springboot.JobSearchApplication.entity.Status;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(User user) {
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // JobSeeker default status APPROVED, Employer default PENDING
        if(user.getRole() == Role.EMPLOYER) {
            user.setStatus(Status.PENDING);
        } else {
            user.setStatus(Status.APPROVED);
        }
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> getAllJobSeekers() {
        return userRepository.findByRole(Role.JOBSEEKER);
    }

    public List<User> getAllEmployers() {
        return userRepository.findByRole(Role.EMPLOYER);
    }

    public List<User> getPendingEmployers() {
        return userRepository.findByRoleAndStatus(Role.EMPLOYER, Status.PENDING);
    }

    public User approveEmployer(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setStatus(Status.APPROVED);
        return userRepository.save(user);
    }

    public User rejectEmployer(Long id) {
        User user = userRepository.findById(id).orElseThrow();
        user.setStatus(Status.REJECTED);
        return userRepository.save(user);
    }
}
