package com.twg.springboot.JobSearchApplication.payload;

import java.time.LocalDateTime;

public class InterviewRequest {
    private Long applicationId;
    private LocalDateTime interviewDate;

    // Getters and Setters
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

    public LocalDateTime getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDateTime interviewDate) { this.interviewDate = interviewDate; }
}
