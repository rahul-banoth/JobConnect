package com.twg.springboot.JobSearchApplication.service;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.entity.Role;
import com.twg.springboot.JobSearchApplication.entity.Status;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getPendingEmployers() {
        return userRepository.findByRoleAndStatus(Role.EMPLOYER, Status.PENDING);
    }

    public User approveEmployer(Long id) {
        User employer = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        employer.setStatus(Status.APPROVED);
        return userRepository.save(employer);
    }

    public User rejectEmployer(Long id) {
        User employer = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        employer.setStatus(Status.REJECTED);
        return userRepository.save(employer);
    }
}
