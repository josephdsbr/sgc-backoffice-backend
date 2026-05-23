package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.ProcedureType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProcedureSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private ProcedureSpecifications() {
    }

    /**
     * Filtros opcionais combinados com AND (trechos case-insensitive em código, nome e descrição).
     */
    public static Specification<Procedure> withFilters(
            String codeContains,
            String nameContains,
            String descriptionContains,
            ProcedureType type
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (codeContains != null && !codeContains.isBlank()) {
                String pattern = "%" + escapeLike(codeContains.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("code")), pattern, LIKE_ESCAPE));
            }
            if (nameContains != null && !nameContains.isBlank()) {
                String pattern = "%" + escapeLike(nameContains.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern, LIKE_ESCAPE));
            }
            if (descriptionContains != null && !descriptionContains.isBlank()) {
                String pattern = "%" + escapeLike(descriptionContains.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("description")), pattern, LIKE_ESCAPE));
            }

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
