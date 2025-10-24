package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.Application;
import com.twg.springboot.JobSearchApplication.entity.Job;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.ApplicationRepository;
import com.twg.springboot.JobSearchApplication.repository.JobRepository;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // ✅ Post job
    @PostMapping("/post-job")
    public ResponseEntity<?> postJob(@RequestHeader("Authorization") String token,
                                     @RequestBody Job jobRequest) {
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Unauthorized: missing token");
        }

        String email = jwtUtil.extractUsername(token);
        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        if (employer.getRole() != User.Role.EMPLOYER) {
            return ResponseEntity.status(403).body("Only employers can post jobs");
        }
        if (employer.getStatus() != User.Status.APPROVED) {
            return ResponseEntity.status(403).body("Employer not approved by admin");
        }

        jobRequest.setEmployerId(employer.getId());
        jobRequest.setCompanyName(employer.getCompanyName());
        jobRequest.setCreatedAt(LocalDateTime.now());
        jobRequest.setHiredCount(0);
        jobRequest.setStatus(Job.Status.OPEN);
        jobRepository.save(jobRequest);

        return ResponseEntity.ok("Job posted successfully");
    }

    // ✅ Get all jobs posted by this employer
    @GetMapping("/my-jobs")
    public ResponseEntity<?> getEmployerJobs(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token);
        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        List<Job> jobs = jobRepository.findByEmployerId(employer.getId());
        return ResponseEntity.ok(jobs);
    }

    // ✅ Get all applications for a particular job (with Drive link)
    @GetMapping("/job-applications/{jobId}")
    public ResponseEntity<?> getApplicationsForJob(@RequestHeader("Authorization") String token,
                                                   @PathVariable Long jobId) {
        try {
            String email = jwtUtil.extractUsername(token);
            User employer = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Employer not found"));

            if (employer.getRole() != User.Role.EMPLOYER) {
                return ResponseEntity.status(403).body("Only employers can view applications");
            }

            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new RuntimeException("Job not found"));

            if (!Objects.equals(job.getEmployerId(), employer.getId())) {
                return ResponseEntity.status(403).body("You can only view applications for your own jobs");
            }

            List<Application> applications = applicationRepository.findByJobId(jobId);
            if (applications.isEmpty()) {
                return ResponseEntity.ok("No applications for this job yet");
            }

            List<Map<String, Object>> responseList = new ArrayList<>();
            for (Application app : applications) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", app.getId());
                map.put("firstName", app.getFirstName());
                map.put("lastName", app.getLastName());
                map.put("email", app.getEmail());
                map.put("phoneNumber", app.getPhoneNumber());
                map.put("experience", app.getExperience());
                map.put("skills", app.getSkills());
                map.put("status", app.getStatus());
                map.put("remarks", app.getRemarks());
                map.put("appliedAt", app.getAppliedAt());

                // ✅ Include Drive link
                if (app.getResumePath() != null && app.getResumePath().startsWith("http")) {
                    map.put("resumeLink", app.getResumePath());
                } else {
                    map.put("resumeLink", "No resume link provided");
                }

                responseList.add(map);
            }

            return ResponseEntity.ok(responseList);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error fetching applications: " + e.getMessage());
        }
    }

    // ✅ Update application status + remarks
    @PutMapping("/update-application-status/{applicationId}")
    public ResponseEntity<?> updateApplicationStatus(@RequestHeader("Authorization") String token,
                                                     @PathVariable Long applicationId,
                                                     @RequestParam String status,
                                                     @RequestParam(required = false) String remarks) {
        String email = jwtUtil.extractUsername(token);
        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        if (employer.getRole() != User.Role.EMPLOYER) {
            return ResponseEntity.status(403).body("Only employers can update applications");
        }

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        // ✅ FIX: handle NOT_SHORTLISTED normalization safely
        String normalizedStatus = status.toUpperCase().replace("-", "_").replace(" ", "_");
        if (normalizedStatus.equals("NOT_SHORTLISTED")) {
            normalizedStatus = "NOT_SHORTLISTED";
        }

        Application.Status newStatus;
        try {
            newStatus = Application.Status.valueOf(normalizedStatus);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body("Invalid status. Allowed: APPLIED, SHORTLISTED, INTERVIEW, HIRED, NOT_SHORTLISTED");
        }

        application.setStatus(newStatus);
        application.setRemarks(remarks);
        application.setUpdatedAt(LocalDateTime.now());
        applicationRepository.save(application);

        // ✅ Update job status when HIRED
        if (newStatus == Application.Status.HIRED) {
            Job job = jobRepository.findById(application.getJobId())
                    .orElseThrow(() -> new RuntimeException("Job not found"));
            if (job.getHiredCount() < job.getVacancies()) {
                job.setHiredCount(job.getHiredCount() + 1);
                if (job.getHiredCount() >= job.getVacancies()) {
                    job.setStatus(Job.Status.FILLED);
                }
                jobRepository.save(job);
            } else {
                return ResponseEntity.badRequest().body("All vacancies already filled for this job");
            }
        }

        return ResponseEntity.ok("Application status updated to: " + newStatus);
    }

    // ✅ Hired candidates (includes Drive resume link)
    @GetMapping("/hired-candidates/{jobId}")
    public ResponseEntity<?> getHiredCandidatesForJob(@RequestHeader("Authorization") String token,
                                                      @PathVariable Long jobId) {
        String email = jwtUtil.extractUsername(token);
        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        if (employer.getRole() != User.Role.EMPLOYER) {
            return ResponseEntity.status(403).body("Only employers can view hired candidates");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!Objects.equals(job.getEmployerId(), employer.getId())) {
            return ResponseEntity.status(403).body("You can only view hired candidates for your own jobs");
        }

        List<Application> hiredApps = applicationRepository.findByJobIdAndStatus(jobId, Application.Status.HIRED);

        List<Map<String, Object>> details = new ArrayList<>();
        for (Application app : hiredApps) {
            Map<String, Object> d = new HashMap<>();
            d.put("jobTitle", job.getTitle());
            d.put("companyName", job.getCompanyName());
            d.put("salary", job.getSalary());
            d.put("jobseekerName", app.getFirstName() + " " + app.getLastName());
            d.put("email", app.getEmail());
            d.put("appliedAt", app.getAppliedAt());
            d.put("remarks", app.getRemarks());
            d.put("resumeLink", app.getResumePath() != null ? app.getResumePath() : "No resume link provided");
            details.add(d);
        }

        return ResponseEntity.ok(Map.of("count", details.size(), "details", details));
    }

    // ✅ View or download resume (kept legacy support)
    @GetMapping("/view-resume/{applicationId}")
    public ResponseEntity<?> viewResume(@RequestHeader("Authorization") String token,
                                        @PathVariable Long applicationId) {
        try {
            String email = jwtUtil.extractUsername(token);
            User employer = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Employer not found"));

            if (employer.getRole() != User.Role.EMPLOYER) {
                return ResponseEntity.status(403).body("Only employers can view resumes");
            }

            Application application = applicationRepository.findById(applicationId)
                    .orElseThrow(() -> new RuntimeException("Application not found"));

            String resumePath = application.getResumePath();
            if (resumePath == null || resumePath.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No resume uploaded for this application");
            }

            if (resumePath.startsWith("http")) {
                return ResponseEntity.ok(Map.of(
                        "message", "Resume is stored as a link",
                        "resumeLink", resumePath
                ));
            }

            File resumeFile = new File(resumePath);
            if (!resumeFile.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resume file not found on server");
            }

            Resource fileResource = new FileSystemResource(resumeFile);
            String contentType = Files.probeContentType(resumeFile.toPath());

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resumeFile.getName() + "\"")
                    .body(fileResource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error while fetching resume: " + e.getMessage());
        }
    }
}
