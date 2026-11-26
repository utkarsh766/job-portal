package com.jobportal.dto;

import com.jobportal.entity.JobStatus;
import com.jobportal.entity.JobType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record JobResponse(Long id, String title, String description, String location, JobType jobType,
                          Double minExperience, Integer salaryMin, Integer salaryMax, JobStatus status,
                          LocalDateTime postedAt, LocalDate lastDate, Long companyId, String companyName,
                          List<String> skills) {
}
