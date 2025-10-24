/*
package com.twg.springboot.JobSearchApplication.controller;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // -------------------- Admin Login --------------------
    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request) {
        User admin = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()) ||
                !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            return ResponseEntity.status(401).body("Invalid admin credentials");
        }

        // Pass both username and role
        String token = jwtUtil.generateToken(admin.getEmail(), "ADMIN");

        return ResponseEntity.ok(new AdminLoginResponse(admin.getName(), token));
    }

    // -------------------- Fetch Pending Employers --------------------
    @GetMapping("/pending-employers")
    public ResponseEntity<?> getPendingEmployers(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer "))
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");

        String jwtToken = token.substring(7); // Remove "Bearer " prefix
        String email;
        try {
            email = jwtUtil.extractUsername(jwtToken);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token: " + e.getMessage());
        }

        // Optional: Verify role is ADMIN
        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        List<User> pendingEmployers = userRepository.findPendingEmployers();
        if (pendingEmployers.isEmpty())
            return ResponseEntity.ok("No pending employers found");

        return ResponseEntity.ok(pendingEmployers);
    }

    // -------------------- Approve Employer --------------------
    @PostMapping("/approve/{id}")
    public ResponseEntity<?> approveEmployer(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        String jwtToken = token.substring(7);
        String email = jwtUtil.extractUsername(jwtToken);

        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.APPROVED);
        employer.setRejectionReason(null);
        userRepository.save(employer);
        return ResponseEntity.ok("Employer approved successfully");
    }

    // -------------------- Reject Employer (With Reason) --------------------
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> rejectEmployer(@PathVariable Long id,
                                            @RequestHeader("Authorization") String token,
                                            @RequestBody RejectRequest request) {
        String jwtToken = token.substring(7);
        String email = jwtUtil.extractUsername(jwtToken);

        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.REJECTED);
        employer.setRejectionReason(request.getReason());
        userRepository.save(employer);

        return ResponseEntity.ok("Employer rejected successfully with reason: " + request.getReason());
    }

    // -------------------- Fetch All Approved Employers --------------------
    @GetMapping("/approved-employers")
    public ResponseEntity<?> getApprovedEmployers(@RequestHeader("Authorization") String token) {
        String jwtToken = token.substring(7);
        String email = jwtUtil.extractUsername(jwtToken);

        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        List<User> approvedEmployers = userRepository.findApprovedEmployers();
        long count = userRepository.countApprovedEmployers();

        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("approvedEmployers", approvedEmployers);

        return ResponseEntity.ok(response);
    }

    // -------------------- DTO Classes --------------------
    static class LoginRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    static class AdminLoginResponse {
        private String name;
        private String token;
        public AdminLoginResponse(String name, String token) {
            this.name = name;
            this.token = token;
        }
        public String getName() { return name; }
        public String getToken() { return token; }
    }

    static class RejectRequest {
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}

*/


/*
package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // -------------------- Admin Login --------------------
    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request) {
        User admin = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()) ||
                !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            return ResponseEntity.status(401).body("Invalid admin credentials");
        }

        // Pass both username and role
        String token = jwtUtil.generateToken(admin.getEmail(), "ADMIN");

        return ResponseEntity.ok(new AdminLoginResponse(admin.getName(), token));
    }

    // -------------------- Fetch Pending Employers --------------------
    @GetMapping("/pending-employers")
    public ResponseEntity<?> getPendingEmployers(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");

        List<User> pendingEmployers = userRepository.findPendingEmployers();
        if (pendingEmployers.isEmpty())
            return ResponseEntity.ok("No pending employers found");

        return ResponseEntity.ok(pendingEmployers);
    }

    // -------------------- Approve Employer --------------------
    @PostMapping("/approve/{id}")
    public ResponseEntity<?> approveEmployer(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.APPROVED);
        employer.setRejectionReason(null);
        userRepository.save(employer);
        return ResponseEntity.ok("Employer approved successfully");
    }

    // -------------------- Reject Employer (With Reason) --------------------
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> rejectEmployer(@PathVariable Long id,
                                            @RequestHeader("Authorization") String token,
                                            @RequestBody RejectRequest request) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.REJECTED);
        employer.setRejectionReason(request.getReason());
        userRepository.save(employer);

        return ResponseEntity.ok("Employer rejected successfully with reason: " + request.getReason());
    }

    // -------------------- Fetch All Approved Employers --------------------
    @GetMapping("/approved-employers")
    public ResponseEntity<?> getApprovedEmployers(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized");

        List<User> approvedEmployers = userRepository.findApprovedEmployers();
        long count = userRepository.countApprovedEmployers();

        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("approvedEmployers", approvedEmployers);

        return ResponseEntity.ok(response);
    }

    // -------------------- Get Jobseeker Count --------------------
    @GetMapping("/jobseeker-stats")
    public ResponseEntity<?> getJobseekerStats(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized");

        long count = userRepository.countJobseekers();
        Map<String, Object> response = new HashMap<>();
        response.put("jobseekerCount", count);
        return ResponseEntity.ok(response);
    }

    // -------------------- Track Jobseeker-Company Shortlist --------------------
    @GetMapping("/shortlisted")
    public ResponseEntity<?> getShortlistedJobseekers(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer admin-token"))
            return ResponseEntity.status(401).body("Unauthorized");

        // Fetch jobseeker name, company name, role, and LPA
        List<Object[]> shortlistedList = userRepository.findShortlistedJobseekersWithCompanies();
        if (shortlistedList.isEmpty())
            return ResponseEntity.ok("No shortlisted jobseekers found");

        List<Map<String, Object>> formatted = new ArrayList<>();
        for (Object[] row : shortlistedList) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("jobseekerName", (String) row[0]);
            entry.put("companyName", (String) row[1]);
            entry.put("role", row[2] != null ? row[2].toString() : "N/A");
            entry.put("lpa", row[3] != null ? row[3].toString() : "N/A");
            formatted.add(entry);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("shortlistedCount", shortlistedList.size());
        response.put("details", formatted);

        return ResponseEntity.ok(response);
    }

    // -------------------- DTO Classes --------------------
    static class LoginRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    static class AdminLoginResponse {
        private String name;
        private String token;
        public AdminLoginResponse(String name, String token) {
            this.name = name;
            this.token = token;
        }
        public String getName() { return name; }
        public String getToken() { return token; }
    }

    static class RejectRequest {
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
*/


package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.repository.UserRepository;
import com.twg.springboot.JobSearchApplication.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // -------------------- Admin Login --------------------
    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request) {
        User admin = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()) ||
                !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            return ResponseEntity.status(401).body("Invalid admin credentials");
        }

        // Pass both username and role
        String token = jwtUtil.generateToken(admin.getEmail(), "ADMIN");

        return ResponseEntity.ok(new AdminLoginResponse(admin.getName(), token));
    }

    // -------------------- Fetch Pending Employers --------------------
    @GetMapping("/pending-employers")
    public ResponseEntity<?> getPendingEmployers(@RequestHeader("Authorization") String token) {
        User admin = validateAdminToken(token);
        if (admin == null) return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        List<User> pendingEmployers = userRepository.findPendingEmployers();
        if (pendingEmployers.isEmpty())
            return ResponseEntity.ok("No pending employers found");

        return ResponseEntity.ok(pendingEmployers);
    }

    // -------------------- Approve Employer --------------------
    @PostMapping("/approve/{id}")
    public ResponseEntity<?> approveEmployer(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        User admin = validateAdminToken(token);
        if (admin == null) return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.APPROVED);
        employer.setRejectionReason(null);
        userRepository.save(employer);
        return ResponseEntity.ok("Employer approved successfully");
    }

    // -------------------- Reject Employer (With Reason) --------------------
    @PostMapping("/reject/{id}")
    public ResponseEntity<?> rejectEmployer(@PathVariable Long id,
                                            @RequestHeader("Authorization") String token,
                                            @RequestBody RejectRequest request) {
        User admin = validateAdminToken(token);
        if (admin == null) return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        User employer = userRepository.findById(id).orElse(null);
        if (employer == null || !"EMPLOYER".equalsIgnoreCase(employer.getRole().toString()))
            return ResponseEntity.status(404).body("Employer not found");

        employer.setStatus(User.Status.REJECTED);
        employer.setRejectionReason(request.getReason());
        userRepository.save(employer);

        return ResponseEntity.ok("Employer rejected successfully with reason: " + request.getReason());
    }

    // -------------------- Fetch All Approved Employers --------------------
    @GetMapping("/approved-employers")
    public ResponseEntity<?> getApprovedEmployers(@RequestHeader("Authorization") String token) {
        User admin = validateAdminToken(token);
        if (admin == null) return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        List<User> approvedEmployers = userRepository.findApprovedEmployers();
        long count = userRepository.countApprovedEmployers();

        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        response.put("approvedEmployers", approvedEmployers);

        return ResponseEntity.ok(response);
    }

    // -------------------- Jobseeker Stats --------------------
    @GetMapping("/jobseeker-stats")
    public ResponseEntity<?> getJobseekerStats(@RequestHeader("Authorization") String token) {
        User admin = validateAdminToken(token);
        if (admin == null) return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        long count = userRepository.countJobseekers();
        Map<String, Object> response = new HashMap<>();
        response.put("jobseekerCount", count);

        return ResponseEntity.ok(response);
    }

    // -------------------- Shortlisted Jobseekers --------------------
 // -------------------- Track Hired Jobseekers --------------------
    @GetMapping("/hired")
    public ResponseEntity<?> getHiredJobseekers(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer "))
            return ResponseEntity.status(401).body("Unauthorized: Invalid or missing token");

        String jwtToken = token.substring(7);
        String email;
        try {
            email = jwtUtil.extractUsername(jwtToken);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token: " + e.getMessage());
        }

        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return ResponseEntity.status(403).body("Forbidden: Only admin can access");

        // Fetch all hired jobseekers
        List<Object[]> hiredList = userRepository.findHiredJobseekersWithCompanies();
        if (hiredList.isEmpty())
            return ResponseEntity.ok("No hired jobseekers found");

        List<Map<String, Object>> formatted = new ArrayList<>();
        for (Object[] row : hiredList) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("jobseekerName", (String) row[0]);
            entry.put("companyName", (String) row[1]);
            entry.put("title", row[2] != null ? row[2].toString() : "N/A");
            entry.put("salary", row[3] != null ? row[3].toString() : "N/A");
            formatted.add(entry);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("hiredCount", hiredList.size());
        response.put("details", formatted);

        return ResponseEntity.ok(response);
    }


    // -------------------- Helper Method: Validate Admin Token --------------------
    private User validateAdminToken(String token) {
        if (token == null || !token.startsWith("Bearer ")) return null;
        String jwtToken = token.substring(7);
        String email;
        try {
            email = jwtUtil.extractUsername(jwtToken);
        } catch (Exception e) {
            return null;
        }

        User admin = userRepository.findByEmail(email).orElse(null);
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole().toString()))
            return null;

        return admin;
    }

    // -------------------- DTO Classes --------------------
    static class LoginRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    static class AdminLoginResponse {
        private String name;
        private String token;
        public AdminLoginResponse(String name, String token) {
            this.name = name;
            this.token = token;
        }
        public String getName() { return name; }
        public String getToken() { return token; }
    }

    static class RejectRequest {
        private String reason;
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}

