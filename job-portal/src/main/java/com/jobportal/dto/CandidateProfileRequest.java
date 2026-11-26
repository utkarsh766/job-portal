package com.jobportal.dto;

import jakarta.validation.constraints.*;

public record CandidateProfileRequest(
        @Size(max = 15) String phone,
        @Size(max = 100) String location,
        @Size(max = 200) String education,
        @PositiveOrZero(message = "Experience cannot be negative") Double experienceYears,
        @Size(max = 500) String skills) {
}
