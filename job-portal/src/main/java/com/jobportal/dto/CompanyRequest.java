package com.jobportal.dto;

import jakarta.validation.constraints.*;

public record CompanyRequest(
        @NotBlank(message = "Company name is required") @Size(max = 150) String name,
        @Size(max = 2000) String description,
        @Size(max = 200) String website,
        @Size(max = 100) String location) {
}
