package com.twg.springboot.JobSearchApplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.twg.springboot.JobSearchApplication.repository")
@EntityScan(basePackages = "com.twg.springboot.JobSearchApplication.entity")
public class JobSearchApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobSearchApplication.class, args);
    }
}
