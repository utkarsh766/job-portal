package com.jobportal.service;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplyRequest;
import com.jobportal.entity.*;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.security.CurrentUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobService jobService;
    private final CurrentUser currentUser;

    public ApplicationService(JobApplicationRepository applicationRepository, JobService jobService,
                              CurrentUser currentUser) {
        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
        this.currentUser = currentUser;
    }

    // ---------- candidate ----------

    @Transactional
    public ApplicationResponse apply(ApplyRequest req) {
        User candidate = currentUser.get();
        Job job = jobService.findJob(req.jobId());

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is closed");
        }
        if (job.getLastDate() != null && job.getLastDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("The last date to apply has passed");
        }
        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new BadRequestException("You have already applied for this job");
        }

        JobApplication app = new JobApplication();
        app.setJob(job);
        app.setCandidate(candidate);
        app.setCoverNote(req.coverNote());
        return toResponse(applicationRepository.save(app));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> myApplications() {
        User candidate = currentUser.get();
        return applicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidate.getId())
                .stream().map(this::toResponse).toList();
    }

    // ---------- recruiter ----------

    @Transactional(readOnly = true)
    public List<ApplicationResponse> applicationsForJob(Long jobId) {
        Job job = jobService.findJob(jobId);
        assertOwner(job);
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, ApplicationStatus status) {
        JobApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id " + applicationId));
        assertOwner(app.getJob());
        app.setStatus(status);
        return toResponse(applicationRepository.save(app));
    }

    // ---------- helpers ----------

    private void assertOwner(Job job) {
        Long ownerId = job.getCompany().getRecruiter().getId();
        if (!ownerId.equals(currentUser.get().getId())) {
            throw new AccessDeniedException("You do not own this job");
        }
    }

    private ApplicationResponse toResponse(JobApplication a) {
        Job job = a.getJob();
        User candidate = a.getCandidate();
        return new ApplicationResponse(a.getId(), job.getId(), job.getTitle(), job.getCompany().getName(),
                candidate.getId(), candidate.getFullName(), candidate.getEmail(),
                a.getStatus(), a.getCoverNote(), a.getAppliedAt());
    }
}
