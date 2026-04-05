package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Beneficiary;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class BeneficiarySpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private BeneficiarySpecifications() {
    }

    /**
     * Filtros opcionais combinados com AND. CPFs esperam apenas dígitos (normalizados no service).
     */
    public static Specification<Beneficiary> withFilters(
            String cpfDigits,
            String nomeContains,
            Boolean ativo,
            String carteiraContains,
            String responsibleCpfDigits
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (cpfDigits != null && !cpfDigits.isBlank()) {
                if (cpfDigits.length() == 11) {
                    predicates.add(cb.equal(root.get("cpf"), cpfDigits));
                } else {
                    String pattern = "%" + escapeLike(cpfDigits) + "%";
                    predicates.add(cb.like(root.get("cpf"), pattern, LIKE_ESCAPE));
                }
            }

            if (nomeContains != null && !nomeContains.isBlank()) {
                String pattern = "%" + escapeLike(nomeContains.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("responsibleName")), pattern, LIKE_ESCAPE));
            }

            if (ativo != null) {
                predicates.add(cb.equal(root.get("active"), ativo));
            }

            if (carteiraContains != null && !carteiraContains.isBlank()) {
                String pattern = "%" + escapeLike(carteiraContains.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("cardNumber")), pattern, LIKE_ESCAPE));
            }

            if (responsibleCpfDigits != null && !responsibleCpfDigits.isBlank()) {
                if (responsibleCpfDigits.length() == 11) {
                    predicates.add(cb.equal(root.get("responsibleCpf"), responsibleCpfDigits));
                } else {
                    String pattern = "%" + escapeLike(responsibleCpfDigits) + "%";
                    predicates.add(cb.like(root.get("responsibleCpf"), pattern, LIKE_ESCAPE));
                }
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
