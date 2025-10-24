package com.twg.springboot.JobSearchApplication.payload;

public class ApplicationRequest {
    private Long jobId;
    private Long jobseekerId;

    // Getters and Setters
    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public Long getJobseekerId() { return jobseekerId; }
    public void setJobseekerId(Long jobseekerId) { this.jobseekerId = jobseekerId; }
}
