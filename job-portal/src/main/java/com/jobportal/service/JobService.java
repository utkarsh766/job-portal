package com.jobportal.service;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.PageResponse;
import com.jobportal.entity.*;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.SkillRepository;
import com.jobportal.security.CurrentUser;
import com.jobportal.spec.JobSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final SkillRepository skillRepository;
    private final CurrentUser currentUser;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository,
                      SkillRepository skillRepository, CurrentUser currentUser) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.skillRepository = skillRepository;
        this.currentUser = currentUser;
    }

    // ---------- public ----------

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> search(String keyword, String location, JobType jobType,
                                            Double maxExperience, String skill, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "postedAt"));
        Page<Job> result = jobRepository.findAll(
                JobSpecifications.search(keyword, location, jobType, maxExperience, skill), pageable);
        List<JobResponse> content = result.getContent().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public JobResponse getById(Long id) {
        return toResponse(findJob(id));
    }

    // ---------- recruiter ----------

    @Transactional
    public JobResponse create(JobRequest req) {
        User recruiter = currentUser.get();
        Company company = companyRepository.findByRecruiterId(recruiter.getId())
                .orElseThrow(() -> new BadRequestException("Create your company profile before posting jobs"));
        Job job = new Job();
        job.setCompany(company);
        applyRequest(job, req);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse update(Long id, JobRequest req) {
        Job job = getOwnedJob(id);
        applyRequest(job, req);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse close(Long id) {
        Job job = getOwnedJob(id);
        job.setStatus(JobStatus.CLOSED);
        return toResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs() {
        User recruiter = currentUser.get();
        return jobRepository.findByCompany_Recruiter_IdOrderByPostedAtDesc(recruiter.getId())
                .stream().map(this::toResponse).toList();
    }

    // ---------- admin ----------

    @Transactional
    public void adminDelete(Long id) {
        Job job = findJob(id);
        jobRepository.delete(job);
    }

    // ---------- helpers ----------

    public Job findJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id " + id));
    }

    private Job getOwnedJob(Long id) {
        Job job = findJob(id);
        Long ownerId = job.getCompany().getRecruiter().getId();
        if (!ownerId.equals(currentUser.get().getId())) {
            throw new AccessDeniedException("You do not own this job");
        }
        return job;
    }

    private void applyRequest(Job job, JobRequest req) {
        if (req.salaryMin() != null && req.salaryMax() != null && req.salaryMin() > req.salaryMax()) {
            throw new BadRequestException("salaryMin cannot be greater than salaryMax");
        }
        job.setTitle(req.title().trim());
        job.setDescription(req.description());
        job.setLocation(req.location());
        job.setJobType(req.jobType());
        job.setMinExperience(req.minExperience() == null ? 0.0 : req.minExperience());
        job.setSalaryMin(req.salaryMin());
        job.setSalaryMax(req.salaryMax());
        job.setLastDate(req.lastDate());
        job.setSkills(resolveSkills(req.skills()));
    }

    private Set<Skill> resolveSkills(List<String> names) {
        Set<Skill> result = new HashSet<>();
        if (names == null) {
            return result;
        }
        for (String name : names) {
            if (name == null || name.isBlank()) {
                continue;
            }
            String trimmed = name.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed)));
            result.add(skill);
        }
        return result;
    }

    private JobResponse toResponse(Job j) {
        Company c = j.getCompany();
        List<String> skillNames = j.getSkills().stream().map(Skill::getName).sorted().toList();
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(), j.getJobType(),
                j.getMinExperience(), j.getSalaryMin(), j.getSalaryMax(), j.getStatus(), j.getPostedAt(),
                j.getLastDate(), c.getId(), c.getName(), skillNames);
    }
}
