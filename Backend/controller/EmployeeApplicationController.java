package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.Application;
import com.twg.springboot.JobSearchApplication.entity.Job;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.ApplicationRepository;
import com.twg.springboot.JobSearchApplication.repository.JobRepository;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/employee/applications")
public class EmployeeApplicationController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    // -------------------- 1️⃣ Update Application Status --------------------
    @PutMapping("/update-status/{applicationId}")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody StatusUpdateRequest request) {

        Application application = applicationRepository.findById(applicationId).orElse(null);
        if (application == null) {
            return ResponseEntity.status(404).body("Application not found");
        }

        // Update application status & remarks
        application.setStatus(Application.Status.valueOf(request.getStatus().toUpperCase()));
        application.setRemarks(request.getRemarks());
        application.setUpdatedAt(LocalDateTime.now());
        applicationRepository.save(application);

        // Auto-increment hired count when status is HIRED
        if (application.getStatus() == Application.Status.HIRED) {
            Job job = jobRepository.findById(application.getJobId()).orElse(null);
            if (job != null) {
                int newCount = job.getHiredCount() + 1;
                job.setHiredCount(newCount);

                if (newCount >= job.getVacancies()) {
                    job.setStatus(Job.Status.FILLED);
                }

                jobRepository.save(job);
            }
        }

        return ResponseEntity.ok("Application status updated successfully to: " + application.getStatus());
    }

    // -------------------- 2️⃣ Get All Applications for Employer --------------------
    @GetMapping("/by-employer/{employerId}")
    public ResponseEntity<?> getApplicationsByEmployer(@PathVariable Long employerId) {
        List<Object[]> results = applicationRepository.findApplicationsWithJobDetailsByEmployerId(employerId);

        if (results.isEmpty()) {
            return ResponseEntity.ok("No applications found for this employer");
        }

        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("applicationId", row[0]);
            entry.put("jobTitle", row[1]);
            entry.put("jobseekerName", row[2]);
            entry.put("status", row[3]);
            entry.put("appliedAt", row[4]);
            entry.put("remarks", row[5]);
            response.add(entry);
        }

        return ResponseEntity.ok(response);
    }

    // -------------------- 3️⃣ Get Hired Applicants for Employer --------------------
    @GetMapping("/hired/{employerId}")
    public ResponseEntity<?> getHiredApplicants(@PathVariable Long employerId) {
        List<Object[]> results = applicationRepository.findHiredApplicantsByEmployerId(employerId);

        if (results.isEmpty()) {
            return ResponseEntity.ok("No hired applicants found for this employer");
        }

        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("jobTitle", row[0]);
            map.put("jobseekerName", row[1]);
            map.put("appliedAt", row[2]);
            response.add(map);
        }

        return ResponseEntity.ok(response);
    }

    // -------------------- DTO --------------------
    public static class StatusUpdateRequest {
        private String status; // APPLIED, SHORTLISTED, INTERVIEW, HIRED
        private String remarks;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getRemarks() { return remarks; }
        public void setRemarks(String remarks) { this.remarks = remarks; }
    }
}
