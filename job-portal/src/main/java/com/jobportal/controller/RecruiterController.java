package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.CompanyService;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterController {

    private final CompanyService companyService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterController(CompanyService companyService, JobService jobService,
                               ApplicationService applicationService) {
        this.companyService = companyService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    // ----- company -----

    @PostMapping("/company")
    public ResponseEntity<CompanyResponse> createCompany(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.create(request));
    }

    @GetMapping("/company")
    public CompanyResponse getCompany() {
        return companyService.getMine();
    }

    @PutMapping("/company")
    public CompanyResponse updateCompany(@Valid @RequestBody CompanyRequest request) {
        return companyService.update(request);
    }

    // ----- jobs -----

    @PostMapping("/jobs")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @GetMapping("/jobs")
    public List<JobResponse> myJobs() {
        return jobService.myJobs();
    }

    @PutMapping("/jobs/{id}")
    public JobResponse updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return jobService.update(id, request);
    }

    @PatchMapping("/jobs/{id}/close")
    public JobResponse closeJob(@PathVariable Long id) {
        return jobService.close(id);
    }

    // ----- applications -----

    @GetMapping("/jobs/{jobId}/applications")
    public List<ApplicationResponse> applicationsForJob(@PathVariable Long jobId) {
        return applicationService.applicationsForJob(jobId);
    }

    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody StatusUpdateRequest request) {
        return applicationService.updateStatus(id, request.status());
    }
}
