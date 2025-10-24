package com.twg.springboot.JobSearchApplication.payload;

import com.twg.springboot.JobSearchApplication.entity.Role;

public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private Role role; // JOBSEEKER or EMPLOYER
    private String companyName; // Optional for employer

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}
