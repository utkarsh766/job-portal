package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.CandidateProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidate")
@PreAuthorize("hasRole('CANDIDATE')")
public class CandidateController {

    private final CandidateProfileService profileService;
    private final ApplicationService applicationService;

    public CandidateController(CandidateProfileService profileService, ApplicationService applicationService) {
        this.profileService = profileService;
        this.applicationService = applicationService;
    }

    @GetMapping("/profile")
    public CandidateProfileResponse getProfile() {
        return profileService.getMine();
    }

    @PutMapping("/profile")
    public CandidateProfileResponse updateProfile(@Valid @RequestBody CandidateProfileRequest request) {
        return profileService.update(request);
    }

    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> apply(@Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.apply(request));
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> myApplications() {
        return applicationService.myApplications();
    }
}
