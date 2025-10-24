package com.twg.springboot.JobSearchApplication.controller;

import com.twg.springboot.JobSearchApplication.entity.Application;
import com.twg.springboot.JobSearchApplication.entity.Job;
import com.twg.springboot.JobSearchApplication.entity.User;
import com.twg.springboot.JobSearchApplication.payload.ApplicationRequest;
import com.twg.springboot.JobSearchApplication.service.ApplicationService;
import com.twg.springboot.JobSearchApplication.service.JobService;
import com.twg.springboot.JobSearchApplication.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @PostMapping("/apply")
    public Application applyJob(@RequestBody ApplicationRequest request) {
        Job job = jobService.getAllJobs().stream().filter(j -> j.getId().equals(request.getJobId())).findFirst().orElseThrow();
        User jobseeker = userService.findByEmail("placeholder@example.com").orElseThrow(); // Replace with real auth
        Application application = new Application();
        application.setJob(job);
        application.setJobseeker(jobseeker);
        return applicationService.apply(application);
    }
}
