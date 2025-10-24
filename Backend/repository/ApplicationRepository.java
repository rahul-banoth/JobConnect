package com.twg.springboot.JobSearchApplication.repository;

import com.twg.springboot.JobSearchApplication.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // ✅ Find all applications for a specific job
    List<Application> findByJobId(Long jobId);

    // ✅ Find all applications for a list of job IDs with a specific status
    List<Application> findByJobIdInAndStatus(List<Long> jobIds, Application.Status status);

    // ✅ Find all applications for a list of job IDs (any status)
    List<Application> findByJobIdIn(List<Long> jobIds);

    // ✅ Find all applications for a specific job and status
    List<Application> findByJobIdAndStatus(Long jobId, Application.Status status);

    // ✅ Find all applications for a specific jobseeker (for jobseeker dashboard)
    List<Application> findByJobseekerId(Long jobseekerId);

    // ✅ Check if a jobseeker has already applied for a specific job
    Optional<Application> findByJobIdAndJobseekerId(Long jobId, Long jobseekerId);
}
