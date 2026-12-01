package com.aydanas.tracker.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class JobApplicationService {

    private final JobApplicationRepository repository;

    public JobApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<JobApplication> findAll(ApplicationStatus status) {
        return status == null
                ? repository.findAllByOrderByIdDesc()
                : repository.findByStatusOrderByIdDesc(status);
    }

    @Transactional(readOnly = true)
    public JobApplication findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ApplicationNotFoundException(id));
    }

    public JobApplication create(JobApplication application) {
        application.setId(null);
        if (application.getStatus() == null) {
            application.setStatus(ApplicationStatus.TO_APPLY);
        }
        stampAppliedDate(application);
        return repository.save(application);
    }

    public JobApplication update(Long id, JobApplication changes) {
        JobApplication existing = findById(id);
        existing.setCompany(changes.getCompany());
        existing.setPosition(changes.getPosition());
        existing.setLocation(changes.getLocation());
        existing.setUrl(changes.getUrl());
        existing.setNotes(changes.getNotes());
        existing.setAppliedOn(changes.getAppliedOn());
        if (changes.getStatus() != null) {
            existing.setStatus(changes.getStatus());
        }
        stampAppliedDate(existing);
        return existing;
    }

    public JobApplication updateStatus(Long id, ApplicationStatus status) {
        JobApplication existing = findById(id);
        existing.setStatus(status);
        stampAppliedDate(existing);
        return existing;
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    @Transactional(readOnly = true)
    public Map<ApplicationStatus, Long> stats() {
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            counts.put(status, repository.countByStatus(status));
        }
        return counts;
    }

    /** Records today's date the first time an application leaves the TO_APPLY state. */
    private void stampAppliedDate(JobApplication application) {
        if (application.getStatus() != ApplicationStatus.TO_APPLY && application.getAppliedOn() == null) {
            application.setAppliedOn(LocalDate.now());
        }
    }
}
