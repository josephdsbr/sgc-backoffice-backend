package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateInjunctionRequest;
import com.neat.sgcbackofficebackend.dto.InjunctionDTO;
import com.neat.sgcbackofficebackend.dto.UpdateInjunctionRequest;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Court;
import com.neat.sgcbackofficebackend.entity.District;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.entity.Judge;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import com.neat.sgcbackofficebackend.repository.ProcedureRepository;
import com.neat.sgcbackofficebackend.repository.ProfessionalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InjunctionService {

    private final InjunctionRepository injunctionRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final ProfessionalRepository professionalRepository;
    private final ProcedureRepository procedureRepository;
    private final DistrictService districtService;
    private final CourtService courtService;
    private final JudgeService judgeService;

    public InjunctionService(
            InjunctionRepository injunctionRepository,
            BeneficiaryRepository beneficiaryRepository,
            ProfessionalRepository professionalRepository,
            ProcedureRepository procedureRepository,
            DistrictService districtService,
            CourtService courtService,
            JudgeService judgeService
    ) {
        this.injunctionRepository = injunctionRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.professionalRepository = professionalRepository;
        this.procedureRepository = procedureRepository;
        this.districtService = districtService;
        this.courtService = courtService;
        this.judgeService = judgeService;
    }

    @Transactional(readOnly = true)
    public Page<InjunctionDTO> findAll(Pageable pageable, UUID beneficiaryId, Boolean active) {
        if (beneficiaryId != null && active != null) {
            return injunctionRepository.findAll(pageable)
                    .map(this::toDTO);
        }
        return injunctionRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public InjunctionDTO getById(UUID id) {
        return injunctionRepository.findByIdWithDetails(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Injunction", id));
    }

    @Transactional
    public InjunctionDTO create(CreateInjunctionRequest request) {
        String number = request.injunctionNumber().trim();
        if (injunctionRepository.existsByInjunctionNumber(number)) {
            throw new IllegalArgumentException("Injunction number already in use: " + number);
        }
        Injunction injunction = new Injunction();
        applyFields(injunction, request);
        injunction = injunctionRepository.save(injunction);
        return getById(injunction.getId());
    }

    @Transactional
    public InjunctionDTO update(UUID id, UpdateInjunctionRequest request) {
        Injunction injunction = injunctionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Injunction", id));
        String number = request.injunctionNumber().trim();
        if (injunctionRepository.existsByInjunctionNumberAndIdNot(number, id)) {
            throw new IllegalArgumentException("Injunction number already in use: " + number);
        }
        applyFields(injunction, request);
        injunctionRepository.save(injunction);
        return getById(id);
    }

    @Transactional
    public InjunctionDTO setActive(UUID id, boolean active) {
        Injunction injunction = injunctionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Injunction", id));
        injunction.setActive(active);
        injunctionRepository.save(injunction);
        return getById(id);
    }

    private void applyFields(Injunction injunction, CreateInjunctionRequest request) {
        injunction.setInjunctionNumber(request.injunctionNumber().trim());
        injunction.setBeneficiary(loadBeneficiary(request.beneficiaryId()));
        injunction.setEmissionDate(request.emissionDate());
        injunction.setActive(request.active());
        injunction.setProfessional(loadProfessional(request.professionalId()));
        injunction.setProcedure(loadProcedure(request.procedureId()));
        injunction.setDistrict(loadDistrictOptional(request.districtId()));
        injunction.setCourt(loadCourtOptional(request.courtId()));
        injunction.setJudge(loadJudgeOptional(request.judgeId()));
        injunction.setInjunctionText(trimToNull(request.injunctionText()));
        injunction.setSessionQuantity(request.sessionQuantity());
        injunction.setFrequencyDetermined(trimToNull(request.frequencyDetermined()));
    }

    private void applyFields(Injunction injunction, UpdateInjunctionRequest request) {
        injunction.setInjunctionNumber(request.injunctionNumber().trim());
        injunction.setBeneficiary(loadBeneficiary(request.beneficiaryId()));
        injunction.setEmissionDate(request.emissionDate());
        injunction.setActive(request.active());
        injunction.setProfessional(loadProfessional(request.professionalId()));
        injunction.setProcedure(loadProcedure(request.procedureId()));
        injunction.setDistrict(loadDistrictOptional(request.districtId()));
        injunction.setCourt(loadCourtOptional(request.courtId()));
        injunction.setJudge(loadJudgeOptional(request.judgeId()));
        injunction.setInjunctionText(trimToNull(request.injunctionText()));
        injunction.setSessionQuantity(request.sessionQuantity());
        injunction.setFrequencyDetermined(trimToNull(request.frequencyDetermined()));
    }

    private Beneficiary loadBeneficiary(UUID id) {
        return beneficiaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", id));
    }

    private Professional loadProfessional(UUID id) {
        return professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professional", id));
    }

    private Procedure loadProcedure(UUID id) {
        return procedureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Procedure", id));
    }

    private District loadDistrictOptional(UUID id) {
        return id == null ? null : districtService.loadActive(id);
    }

    private Court loadCourtOptional(UUID id) {
        return id == null ? null : courtService.loadActive(id);
    }

    private Judge loadJudgeOptional(UUID id) {
        return id == null ? null : judgeService.loadActive(id);
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private InjunctionDTO toDTO(Injunction e) {
        return new InjunctionDTO(
                e.getId(),
                e.getInjunctionNumber(),
                e.getBeneficiary().getId(),
                e.getBeneficiary().getCardNumber(),
                e.getEmissionDate(),
                e.getActive(),
                e.getProfessional().getId(),
                e.getProfessional().getName(),
                e.getProcedure().getId(),
                e.getProcedure().getCode(),
                e.getProcedure().getName(),
                e.getDistrict() != null ? e.getDistrict().getId() : null,
                e.getDistrict() != null ? e.getDistrict().getName() : null,
                e.getCourt() != null ? e.getCourt().getId() : null,
                e.getCourt() != null ? e.getCourt().getName() : null,
                e.getJudge() != null ? e.getJudge().getId() : null,
                e.getJudge() != null ? e.getJudge().getName() : null,
                e.getInjunctionText(),
                e.getSessionQuantity(),
                e.getFrequencyDetermined(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
