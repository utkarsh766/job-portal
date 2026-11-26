package com.jobportal.controller;

import com.jobportal.dto.JobResponse;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.JobType;
import com.jobportal.service.JobService;
import org.springframework.web.bind.annotation.*;

/** Public job browsing (no login needed). */
@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public PageResponse<JobResponse> search(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(required = false) JobType jobType,
                                            @RequestParam(required = false) Double maxExperience,
                                            @RequestParam(required = false) String skill,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return jobService.search(keyword, location, jobType, maxExperience, skill, page, size);
    }

    @GetMapping("/{id}")
    public JobResponse getById(@PathVariable Long id) {
        return jobService.getById(id);
    }
}
