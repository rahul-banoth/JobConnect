package com.twg.springboot.JobSearchApplication.repository;

import com.twg.springboot.JobSearchApplication.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Get all jobs posted by a specific employer
    List<Job> findByEmployerId(Long employerId);

    // Find all jobs by status (e.g., FILLED, OPEN)
    List<Job> findByStatus(Job.Status status);

    // ✅ Corrected: Use 'title' instead of 'role'
    List<Job> findByCompanyNameContainingIgnoreCaseAndLocationContainingIgnoreCaseAndTitleContainingIgnoreCaseAndSkillsContainingIgnoreCase(
            String companyName, String location, String title, String skills
    );
}
