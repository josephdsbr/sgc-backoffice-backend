package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Prescription;
import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PrescriptionSpecifications {

    private PrescriptionSpecifications() {
    }

    public static Specification<Prescription> withFilters(
            UUID companyId,
            UUID beneficiaryId,
            UUID attendanceId,
            PrescriptionStatus status,
            Instant issuedFrom,
            Instant issuedTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            if (beneficiaryId != null) {
                predicates.add(cb.equal(root.get("beneficiary").get("id"), beneficiaryId));
            }
            if (attendanceId != null) {
                predicates.add(cb.equal(root.get("attendance").get("id"), attendanceId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (issuedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("issuedAt"), issuedFrom));
            }
            if (issuedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("issuedAt"), issuedTo));
            }
            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
