package com.aydanas.tracker.application;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStatusOrderByIdDesc(ApplicationStatus status);

    List<JobApplication> findAllByOrderByIdDesc();

    long countByStatus(ApplicationStatus status);
}
