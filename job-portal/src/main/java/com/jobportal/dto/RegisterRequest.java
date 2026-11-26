package com.jobportal.dto;

import com.jobportal.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
        @NotBlank(message = "Password is required") @Size(min = 6, max = 50, message = "Password must be 6-50 characters") String password,
        @NotNull(message = "Role is required (CANDIDATE or RECRUITER)") Role role) {
}
