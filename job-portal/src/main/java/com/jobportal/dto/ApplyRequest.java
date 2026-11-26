package com.jobportal.dto;

import jakarta.validation.constraints.*;

public record ApplyRequest(
        @NotNull(message = "Job id is required") Long jobId,
        @Size(max = 500) String coverNote) {
}
