package com.jobportal.service;

import com.jobportal.dto.CandidateProfileRequest;
import com.jobportal.dto.CandidateProfileResponse;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.User;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateProfileService {

    private final CandidateProfileRepository profileRepository;
    private final CurrentUser currentUser;

    public CandidateProfileService(CandidateProfileRepository profileRepository, CurrentUser currentUser) {
        this.profileRepository = profileRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public CandidateProfileResponse getMine() {
        return toResponse(findOrCreate(currentUser.get()));
    }

    @Transactional
    public CandidateProfileResponse update(CandidateProfileRequest req) {
        CandidateProfile profile = findOrCreate(currentUser.get());
        profile.setPhone(req.phone());
        profile.setLocation(req.location());
        profile.setEducation(req.education());
        profile.setExperienceYears(req.experienceYears() == null ? 0.0 : req.experienceYears());
        profile.setSkills(req.skills());
        return toResponse(profileRepository.save(profile));
    }

    private CandidateProfile findOrCreate(User user) {
        return profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            CandidateProfile p = new CandidateProfile();
            p.setUser(user);
            return profileRepository.save(p);
        });
    }

    private CandidateProfileResponse toResponse(CandidateProfile p) {
        User u = p.getUser();
        return new CandidateProfileResponse(p.getId(), u.getFullName(), u.getEmail(), p.getPhone(),
                p.getLocation(), p.getEducation(), p.getExperienceYears(), p.getSkills());
    }
}
