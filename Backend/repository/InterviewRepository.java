package com.twg.springboot.JobSearchApplication.repository;

import com.twg.springboot.JobSearchApplication.entity.Interview;
import com.twg.springboot.JobSearchApplication.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    Optional<Interview> findByApplication(Application application);
}
