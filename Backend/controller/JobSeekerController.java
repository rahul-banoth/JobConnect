package com.twg.springboot.JobSearchApplication.controller;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;


import com.twg.springboot.JobSearchApplication.entity.Application;
import com.twg.springboot.JobSearchApplication.entity.Job;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.ApplicationRepository;
import com.twg.springboot.JobSearchApplication.repository.JobRepository;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/jobseeker")
public class JobSeekerController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // =============================
    // ✅ APPLY FOR A JOB (with resume link via JSON body)
    // =============================
    @PostMapping("/apply/{jobId}")
    public ResponseEntity<?> applyForJob(
            @RequestHeader("Authorization") String token,
            @PathVariable Long jobId,
            @RequestBody Application applicationRequest // ✅ switched to JSON body
    ) {
        try {
            String jobseekerEmail = jwtUtil.extractUsername(token);
            User jobseeker = userRepository.findByEmail(jobseekerEmail)
                    .orElseThrow(() -> new RuntimeException("Jobseeker not found"));

            if (jobseeker.getRole() != User.Role.JOBSEEKER) {
                return ResponseEntity.status(403).body("Only job seekers can apply for jobs");
            }

            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new RuntimeException("Job not found"));

            // ✅ Job must be OPEN to apply
            if (job.getStatus() != Job.Status.OPEN) {
                return ResponseEntity.status(403).body("This job is no longer open for applications");
            }

            // Prevent duplicate application
            Optional<Application> existing = applicationRepository.findByJobIdAndJobseekerId(jobId, jobseeker.getId());
            if (existing.isPresent()) {
                return ResponseEntity.badRequest().body("You have already applied for this job.");
            }

            // Create and save new application
            Application application = new Application();
            application.setJobId(jobId);
            application.setJobseekerId(jobseeker.getId());
            application.setFirstName(applicationRequest.getFirstName());
            application.setLastName(applicationRequest.getLastName());
            application.setEmail(applicationRequest.getEmail());
            application.setPhoneNumber(applicationRequest.getPhoneNumber());
            application.setExperience(applicationRequest.getExperience());
            application.setSkills(applicationRequest.getSkills());
            application.setResumePath(applicationRequest.getResumePath()); // ✅ Drive link
            application.setStatus(Application.Status.APPLIED);
            application.setAppliedAt(LocalDateTime.now());
            applicationRepository.save(application);

            return ResponseEntity.ok("Application submitted successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error applying for job: " + e.getMessage());
        }
    }

    // =============================
    // ✅ VIEW ALL AVAILABLE JOBS (only OPEN jobs)
    // =============================
    @GetMapping("/jobs")
    public ResponseEntity<?> getAllJobs() {
        List<Job> jobs = jobRepository.findByStatus(Job.Status.OPEN);
        if (jobs.isEmpty()) {
            return ResponseEntity.ok("No open jobs available currently");
        }
        return ResponseEntity.ok(jobs);
    }

    // =============================
    // ✅ VIEW JOBS APPLIED BY JOB SEEKER
    // =============================
 // -------------------- Get All Applications of Logged-In Jobseeker --------------------
    @GetMapping("/my-applications")
    public ResponseEntity<?> getMyApplications(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token);
        User jobseeker = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Jobseeker not found"));

        List<Application> applications = applicationRepository.findByJobseekerId(jobseeker.getId());
        if (applications.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        // ✅ Transform response to include only companyName, role, status, remarks
        List<Map<String, Object>> formatted = new ArrayList<>();

        for (Application app : applications) {
            Job job = jobRepository.findById(app.getJobId()).orElse(null);
            if (job != null) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("companyName", job.getCompanyName());
                entry.put("role", job.getTitle());
                entry.put("location", job.getLocation());
                entry.put("status", app.getStatus());
                entry.put("remarks", app.getRemarks());
                formatted.add(entry);
            }
        }

        return ResponseEntity.ok(formatted);
    }

    // =============================
    // ✅ CHECK STATUS OF SPECIFIC APPLICATION
    // =============================
    @GetMapping("/application-status/{applicationId}")
    public ResponseEntity<?> getApplicationStatus(@RequestHeader("Authorization") String token,
                                                  @PathVariable Long applicationId) {
        String email = jwtUtil.extractUsername(token);
        User jobseeker = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Jobseeker not found"));

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!application.getJobseekerId().equals(jobseeker.getId())) {
            return ResponseEntity.status(403).body("You can only view your own applications");
        }

        String message = "Status: " + application.getStatus();
        if (application.getRemarks() != null) {
            message += " | Remarks: " + application.getRemarks();
        }

        return ResponseEntity.ok(message);
    }

    // =============================
    // ✅ VIEW AVAILABLE JOBS WITH FILTER (only OPEN jobs)
    // =============================
    @GetMapping("/available-jobs")
    public ResponseEntity<?> getAvailableJobs(
            @RequestHeader("Authorization") String token,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String skills
    ) {
        try {
            String jobseekerEmail = jwtUtil.extractUsername(token);
            User jobseeker = userRepository.findByEmail(jobseekerEmail)
                    .orElseThrow(() -> new RuntimeException("Jobseeker not found"));

            List<Job> allJobs = jobRepository.findByStatus(Job.Status.OPEN); // ✅ only open jobs

            List<Job> filteredJobs = allJobs.stream()
                    // exclude jobs already applied by this jobseeker
                    .filter(job -> applicationRepository.findByJobIdAndJobseekerId(job.getId(), jobseeker.getId()).isEmpty())
                    // filter by company name
                    .filter(job -> companyName == null || job.getCompanyName().toLowerCase().contains(companyName.toLowerCase()))
                    // filter by location
                    .filter(job -> location == null || job.getLocation().toLowerCase().contains(location.toLowerCase()))
                    // filter by title
                    .filter(job -> title == null || job.getTitle().toLowerCase().contains(title.toLowerCase()))
                    // filter by skills
                    .filter(job -> skills == null || job.getSkills().toLowerCase().contains(skills.toLowerCase()))
                    .toList();

            if (filteredJobs.isEmpty()) {
                return ResponseEntity.ok("No matching open jobs available currently");
            }

            return ResponseEntity.ok(filteredJobs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching jobs: " + e.getMessage());
        }
    }
}
