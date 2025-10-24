package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.Job;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.payload.JobRequest;
import com.twg.springboot.JobSearchApplication.service.JobService;
import com.twg.springboot.JobSearchApplication.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @PostMapping("/create/{employerId}")
    public Job createJob(@PathVariable Long employerId, @RequestBody JobRequest jobRequest) {
        User employer = userService.findByEmail("placeholder@example.com").orElseThrow(); // Replace with real auth
        Job job = new Job();
        job.setTitle(jobRequest.getTitle());
        job.setDescription(jobRequest.getDescription());
        job.setLocation(jobRequest.getLocation());
        job.setSalary(jobRequest.getSalary());
        job.setSkills(jobRequest.getSkills());
        job.setEmployer(employer);
        return jobService.createJob(job);
    }

    @GetMapping("/all")
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    @GetMapping("/search")
    public List<Job> searchJobs(@RequestParam String keyword) {
        return jobService.searchJobs(keyword);
    }
}
