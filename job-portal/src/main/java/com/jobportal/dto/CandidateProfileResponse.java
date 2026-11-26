package com.jobportal.dto;

public record CandidateProfileResponse(Long id, String fullName, String email, String phone, String location,
                                       String education, Double experienceYears, String skills) {
}
