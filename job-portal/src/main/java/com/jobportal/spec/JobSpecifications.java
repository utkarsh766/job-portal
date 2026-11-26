package com.jobportal.spec;

import com.jobportal.entity.Job;
import com.jobportal.entity.JobStatus;
import com.jobportal.entity.JobType;
import com.jobportal.entity.Skill;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class JobSpecifications {

    private JobSpecifications() {}

    /** Open, non-expired jobs matching the optional filters. */
    public static Specification<Job> search(String keyword, String location, JobType jobType,
                                            Double maxExperience, String skill) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));
            predicates.add(cb.or(
                    cb.isNull(root.get("lastDate")),
                    cb.greaterThanOrEqualTo(root.<LocalDate>get("lastDate"), LocalDate.now())));

            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.<String>get("title")),
                        "%" + keyword.trim().toLowerCase() + "%"));
            }
            if (location != null && !location.isBlank()) {
                predicates.add(cb.like(cb.lower(root.<String>get("location")),
                        "%" + location.trim().toLowerCase() + "%"));
            }
            if (jobType != null) {
                predicates.add(cb.equal(root.get("jobType"), jobType));
            }
            if (maxExperience != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<Double>get("minExperience"), maxExperience));
            }
            if (skill != null && !skill.isBlank()) {
                Join<Job, Skill> skillJoin = root.join("skills", JoinType.INNER);
                predicates.add(cb.equal(cb.lower(skillJoin.<String>get("name")), skill.trim().toLowerCase()));
                query.distinct(true);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
