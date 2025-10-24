package com.twg.springboot.JobSearchApplication.service;

import com.twg.springboot.JobSearchApplication.entity.Interview;
import com.twg.springboot.JobSearchApplication.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    public Interview scheduleInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    public Optional<Interview> getInterviewByApplicationId(Long applicationId) {
        return interviewRepository.findByApplication(interviewRepository.findById(applicationId).orElseThrow());
    }

    public Interview updateInterview(Interview interview) {
        return interviewRepository.save(interview);
    }
}
