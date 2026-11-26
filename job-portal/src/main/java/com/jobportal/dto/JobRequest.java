package com.jobportal.dto;

import com.jobportal.entity.JobType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record JobRequest(
        @NotBlank(message = "Title is required") @Size(max = 150) String title,
        @NotBlank(message = "Description is required") @Size(max = 5000) String description,
        @Size(max = 100) String location,
        @NotNull(message = "Job type is required") JobType jobType,
        @PositiveOrZero Double minExperience,
        @PositiveOrZero Integer salaryMin,
        @PositiveOrZero Integer salaryMax,
        @FutureOrPresent(message = "Last date cannot be in the past") LocalDate lastDate,
        List<String> skills) {
}
