package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.model.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/manage")
public class AdminManagementController {

    @Autowired
    private UserRepository userRepository;

    // Fetch all pending employers
    @GetMapping("/pending-employers")
    public List<User> getPendingEmployers() {
        return userRepository.findByRoleAndStatus("EMPLOYER", "PENDING");
    }

    // Approve employer
    @PutMapping("/approve/{id}")
    public String approveEmployer(@PathVariable Long id) {
        User employer = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        employer.setStatus("APPROVED");
        userRepository.save(employer);
        return "Employer approved successfully!";
    }

    // Reject employer
    @PutMapping("/reject/{id}")
    public String rejectEmployer(@PathVariable Long id) {
        User employer = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        employer.setStatus("REJECTED");
        userRepository.save(employer);
        return "Employer rejected successfully!";
    }
}
