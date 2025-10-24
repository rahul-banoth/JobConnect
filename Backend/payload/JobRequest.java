package com.twg.springboot.JobSearchApplication.payload;

public class JobRequest {
    private String title;
    private String description;
    private String location;
    private String salary;
    private String skills;

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
}
