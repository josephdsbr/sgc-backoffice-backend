package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record UpdateEmergencyAttendanceRequest(
        Instant occurrenceAt,
        @Size(max = 255) String occurrencePlace,
        @Size(max = 255) String street,
        @Size(max = 30) String streetNumber,
        @Size(max = 255) String neighborhood,
        @Size(max = 255) String city,
        @Size(max = 255) String nearbyReference,
        @Size(max = 255) String patientName,
        @Min(0) Integer patientAge,
        String patientCpf,
        @Size(max = 30) String patientDocument,
        List<String> supportFlags,
        @Size(max = 255) String teamNurse,
        @Size(max = 255) String teamNursingTechnician,
        @Size(max = 255) String teamDriver,
        Instant communicationAt,
        Instant departureAt,
        Instant arrivalAt,
        Instant departureFromSceneAt,
        Instant destinationAt,
        Instant returnAt,
        Instant samuBaseAt,
        List<String> qtaFlags,
        List<String> natureFlags,
        List<String> antecedentFlags,
        String presumedSeverity,
        List<String> localAssessmentFlags,
        String confirmedSeverity,
        List<String> consciousnessFlags,
        List<String> motorFunctionFlags,
        List<String> skinMucosaFlags,
        List<String> respiratoryFlags,
        List<String> cardiovascularFlags,
        String chiefComplaint,
        @Size(max = 255) String destinationLabel,
        @Size(max = 255) String destinationOther,
        String notes,
        Boolean releasedOnScene,
        Boolean refusedRemoval,
        Boolean refusedCare
) {}
