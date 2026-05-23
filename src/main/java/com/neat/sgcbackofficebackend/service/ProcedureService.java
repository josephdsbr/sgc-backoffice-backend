package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateProcedureRequest;
import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.dto.UpdateProcedureRequest;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.ProcedureType;
import com.neat.sgcbackofficebackend.repository.ProcedureRepository;
import com.neat.sgcbackofficebackend.repository.ProcedureSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProcedureService {

    private static final Logger log = LoggerFactory.getLogger(ProcedureService.class);

    private final ProcedureRepository procedureRepository;

    public ProcedureService(ProcedureRepository procedureRepository) {
        this.procedureRepository = procedureRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProcedureDTO> findAll(
            Pageable pageable,
            String code,
            String name,
            String description,
            ProcedureType type
    ) {
        Specification<Procedure> spec = ProcedureSpecifications.withFilters(
                trimToNull(code),
                trimToNull(name),
                trimToNull(description),
                type
        );
        return procedureRepository.findAll(spec, pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public ProcedureDTO getById(UUID id) {
        return procedureRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Procedure", id));
    }

    @Transactional
    public ProcedureDTO create(CreateProcedureRequest request) {
        String code = request.code().trim();
        if (procedureRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Procedure code already in use: " + code);
        }
        Procedure procedure = new Procedure();
        procedure.setCode(code);
        procedure.setType(request.type());
        procedure.setName(request.name().trim());
        procedure.setDescription(trimToNull(request.description()));
        procedure.setExpectedApplicationMinutes(request.expectedApplicationMinutes());
        procedure.setValue(request.value());
        procedure = procedureRepository.save(procedure);
        log.info("ProcedureService.create - info - Procedure created: id={}, code={}, type={}",
                procedure.getId(), procedure.getCode(), procedure.getType());
        return toDTO(procedure);
    }

    @Transactional
    public ProcedureDTO update(UUID id, UpdateProcedureRequest request) {
        Procedure procedure = procedureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Procedure", id));
        String code = request.code().trim();
        if (procedureRepository.existsByCodeAndIdNot(code, id)) {
            throw new IllegalArgumentException("Procedure code already in use: " + code);
        }
        procedure.setCode(code);
        procedure.setType(request.type());
        procedure.setName(request.name().trim());
        procedure.setDescription(trimToNull(request.description()));
        procedure.setExpectedApplicationMinutes(request.expectedApplicationMinutes());
        procedure.setValue(request.value());
        return toDTO(procedureRepository.save(procedure));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private ProcedureDTO toDTO(Procedure e) {
        return new ProcedureDTO(
                e.getId(),
                e.getCode(),
                e.getType(),
                e.getName(),
                e.getDescription(),
                e.getExpectedApplicationMinutes(),
                e.getValue(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
