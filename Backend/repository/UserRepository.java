package com.twg.springboot.JobSearchApplication.repository;

import com.twg.springboot.JobSearchApplication.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    // Existing query: fetch pending employers
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYER' AND u.status = 'PENDING'")
    List<User> findPendingEmployers();

    // Fetch all employees (EMPLOYER + JOBSEEKER)
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYER' OR u.role = 'JOBSEEKER'")
    List<User> findAllEmployees();

    // Fetch only APPROVED employers
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYER' AND u.status = 'APPROVED'")
    List<User> findApprovedEmployers();

    // Count of approved employers
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'EMPLOYER' AND u.status = 'APPROVED'")
    long countApprovedEmployers();

    // Count of jobseekers
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'JOBSEEKER'")
    long countJobseekers();

    // Fetch jobseeker application tracking (shortlisted ones)
    // Assuming you have an Application entity for job applications
    // If not, this can be easily adjusted later
 // ✅ Fetch all HIRED jobseekers with company name, job title, and LPA
    @Query("SELECT js.name, j.companyName, j.title, j.salary " +
           "FROM Application a " +
           "JOIN User js ON a.jobseekerId = js.id " +
           "JOIN Job j ON a.jobId = j.id " +
           "WHERE a.status = 'HIRED'")
    List<Object[]> findHiredJobseekersWithCompanies();

}
