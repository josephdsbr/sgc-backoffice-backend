package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.AttendanceType;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AttendanceSpecifications {

    private AttendanceSpecifications() {
    }

    /**
     * @param companyId se não nulo, restringe à empresa; se nulo (visão operadora global), não filtra por company
     */
    public static Specification<Attendance> withFilters(
            UUID companyId,
            AttendanceStatus status,
            AttendanceType attendanceType,
            UUID attendanceId,
            UUID beneficiaryId,
            UUID procedureId,
            Instant requestedFrom,
            Instant requestedTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (attendanceType != null) {
                predicates.add(cb.equal(root.get("attendanceType"), attendanceType));
            }
            if (attendanceId != null) {
                predicates.add(cb.equal(root.get("id"), attendanceId));
            }
            if (beneficiaryId != null) {
                predicates.add(cb.equal(root.get("beneficiary").get("id"), beneficiaryId));
            }
            if (procedureId != null) {
                var injunction = root.join("injunction", JoinType.INNER);
                predicates.add(cb.equal(injunction.get("procedure").get("id"), procedureId));
            }
            if (requestedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("requestedAt"), requestedFrom));
            }
            if (requestedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("requestedAt"), requestedTo));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
