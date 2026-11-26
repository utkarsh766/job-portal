package com.jobportal.dto;

import com.jobportal.entity.Role;
import java.time.LocalDateTime;

public record UserResponse(Long id, String fullName, String email, Role role, boolean active,
                           LocalDateTime createdAt) {
}
