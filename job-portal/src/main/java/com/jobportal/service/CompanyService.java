package com.jobportal.service;

import com.jobportal.dto.CompanyRequest;
import com.jobportal.dto.CompanyResponse;
import com.jobportal.entity.Company;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CurrentUser currentUser;

    public CompanyService(CompanyRepository companyRepository, CurrentUser currentUser) {
        this.companyRepository = companyRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public CompanyResponse create(CompanyRequest req) {
        User recruiter = currentUser.get();
        if (companyRepository.findByRecruiterId(recruiter.getId()).isPresent()) {
            throw new BadRequestException("Company profile already exists. Use PUT to update it");
        }
        Company company = new Company();
        company.setRecruiter(recruiter);
        apply(company, req);
        return toResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public CompanyResponse getMine() {
        return toResponse(findMine());
    }

    @Transactional
    public CompanyResponse update(CompanyRequest req) {
        Company company = findMine();
        apply(company, req);
        return toResponse(companyRepository.save(company));
    }

    private Company findMine() {
        User recruiter = currentUser.get();
        return companyRepository.findByRecruiterId(recruiter.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not created yet"));
    }

    private void apply(Company c, CompanyRequest req) {
        c.setName(req.name().trim());
        c.setDescription(req.description());
        c.setWebsite(req.website());
        c.setLocation(req.location());
    }

    private CompanyResponse toResponse(Company c) {
        return new CompanyResponse(c.getId(), c.getName(), c.getDescription(), c.getWebsite(), c.getLocation());
    }
}
