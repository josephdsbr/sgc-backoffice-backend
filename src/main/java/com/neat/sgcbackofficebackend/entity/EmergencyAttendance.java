package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emergency_attendances")
@NoArgsConstructor
public class EmergencyAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "occurrence_number", nullable = false, unique = true, length = 50)
    private String occurrenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private EmergencyAttendanceStatus status = EmergencyAttendanceStatus.OPEN;

    @Column(name = "occurrence_at", nullable = false)
    private Instant occurrenceAt;

    @Column(name = "occurrence_place", length = 255)
    private String occurrencePlace;

    @Column(name = "street", length = 255)
    private String street;

    @Column(name = "street_number", length = 30)
    private String streetNumber;

    @Column(name = "neighborhood", length = 255)
    private String neighborhood;

    @Column(name = "city", length = 255)
    private String city;

    @Column(name = "nearby_reference", length = 255)
    private String nearbyReference;

    @Column(name = "patient_name", length = 255)
    private String patientName;

    @Column(name = "patient_age")
    private Integer patientAge;

    @Column(name = "patient_cpf", length = 11)
    private String patientCpf;

    @Column(name = "patient_document", length = 30)
    private String patientDocument;

    @Column(name = "support_flags", columnDefinition = "TEXT")
    private String supportFlags;

    @Column(name = "team_nurse", length = 255)
    private String teamNurse;

    @Column(name = "team_nursing_technician", length = 255)
    private String teamNursingTechnician;

    @Column(name = "team_driver", length = 255)
    private String teamDriver;

    @Column(name = "communication_at")
    private Instant communicationAt;
    @Column(name = "departure_at")
    private Instant departureAt;
    @Column(name = "arrival_at")
    private Instant arrivalAt;
    @Column(name = "departure_from_scene_at")
    private Instant departureFromSceneAt;
    @Column(name = "destination_at")
    private Instant destinationAt;
    @Column(name = "return_at")
    private Instant returnAt;
    @Column(name = "samu_base_at")
    private Instant samuBaseAt;

    @Column(name = "qta_flags", columnDefinition = "TEXT")
    private String qtaFlags;

    @Column(name = "nature_flags", columnDefinition = "TEXT")
    private String natureFlags;

    @Column(name = "antecedent_flags", columnDefinition = "TEXT")
    private String antecedentFlags;

    @Enumerated(EnumType.STRING)
    @Column(name = "presumed_severity", length = 20)
    private EmergencySeverity presumedSeverity;

    @Column(name = "local_assessment_flags", columnDefinition = "TEXT")
    private String localAssessmentFlags;

    @Enumerated(EnumType.STRING)
    @Column(name = "confirmed_severity", length = 20)
    private EmergencySeverity confirmedSeverity;

    @Column(name = "consciousness_flags", columnDefinition = "TEXT")
    private String consciousnessFlags;

    @Column(name = "motor_function_flags", columnDefinition = "TEXT")
    private String motorFunctionFlags;

    @Column(name = "skin_mucosa_flags", columnDefinition = "TEXT")
    private String skinMucosaFlags;

    @Column(name = "respiratory_flags", columnDefinition = "TEXT")
    private String respiratoryFlags;

    @Column(name = "cardiovascular_flags", columnDefinition = "TEXT")
    private String cardiovascularFlags;

    @Column(name = "chief_complaint", columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "requester_name", length = 255)
    private String requesterName;

    @Column(name = "requester_phone", length = 30)
    private String requesterPhone;

    @Column(name = "requester_relationship", length = 120)
    private String requesterRelationship;

    @Column(name = "doctor_name", length = 255)
    private String doctorName;

    @Column(name = "doctor_crm", length = 50)
    private String doctorCrm;

    @Column(name = "regulator_name", length = 255)
    private String regulatorName;

    @Column(name = "regulator_contact", length = 120)
    private String regulatorContact;

    @Column(name = "digestive_flags", columnDefinition = "TEXT")
    private String digestiveFlags;

    @Column(name = "urinary_flags", columnDefinition = "TEXT")
    private String urinaryFlags;

    @Column(name = "chief_complaint_flags", columnDefinition = "TEXT")
    private String chiefComplaintFlags;

    @Column(name = "chief_complaint_description", columnDefinition = "TEXT")
    private String chiefComplaintDescription;

    @Column(name = "diagnosis_flags", columnDefinition = "TEXT")
    private String diagnosisFlags;

    @Column(name = "diagnosis_other", length = 500)
    private String diagnosisOther;

    @Column(name = "interventions", columnDefinition = "TEXT")
    private String interventions;

    @Column(name = "nursing_evolution", columnDefinition = "TEXT")
    private String nursingEvolution;

    @Column(name = "has_patient_belongings")
    private Boolean hasPatientBelongings;

    @Column(name = "patient_belongings_description", length = 500)
    private String patientBelongingsDescription;

    @Column(name = "procedure_respiratory_flags", columnDefinition = "TEXT")
    private String procedureRespiratoryFlags;

    @Column(name = "procedure_venous_flags", columnDefinition = "TEXT")
    private String procedureVenousFlags;

    @Column(name = "procedure_general_flags", columnDefinition = "TEXT")
    private String procedureGeneralFlags;

    @Column(name = "procedure_advanced_flags", columnDefinition = "TEXT")
    private String procedureAdvancedFlags;

    @Column(name = "procedure_ventilation_flags", columnDefinition = "TEXT")
    private String procedureVentilationFlags;

    @Column(name = "procedure_other_text", length = 500)
    private String procedureOtherText;

    @Column(name = "destination_label", length = 255)
    private String destinationLabel;

    @Column(name = "destination_other", length = 255)
    private String destinationOther;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "released_on_scene", nullable = false)
    private Boolean releasedOnScene = false;

    @Column(name = "refused_removal", nullable = false)
    private Boolean refusedRemoval = false;

    @Column(name = "refused_care", nullable = false)
    private Boolean refusedCare = false;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_decision", length = 30)
    private EmergencyReviewDecision reviewDecision;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "last_updated_by", nullable = false)
    private User lastUpdatedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (occurrenceAt == null) {
            occurrenceAt = now;
        }
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getOccurrenceNumber() { return occurrenceNumber; }
    public void setOccurrenceNumber(String occurrenceNumber) { this.occurrenceNumber = occurrenceNumber; }
    public EmergencyAttendanceStatus getStatus() { return status; }
    public void setStatus(EmergencyAttendanceStatus status) { this.status = status; }
    public Instant getOccurrenceAt() { return occurrenceAt; }
    public void setOccurrenceAt(Instant occurrenceAt) { this.occurrenceAt = occurrenceAt; }
    public String getOccurrencePlace() { return occurrencePlace; }
    public void setOccurrencePlace(String occurrencePlace) { this.occurrencePlace = occurrencePlace; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getStreetNumber() { return streetNumber; }
    public void setStreetNumber(String streetNumber) { this.streetNumber = streetNumber; }
    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getNearbyReference() { return nearbyReference; }
    public void setNearbyReference(String nearbyReference) { this.nearbyReference = nearbyReference; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public Integer getPatientAge() { return patientAge; }
    public void setPatientAge(Integer patientAge) { this.patientAge = patientAge; }
    public String getPatientCpf() { return patientCpf; }
    public void setPatientCpf(String patientCpf) { this.patientCpf = patientCpf; }
    public String getPatientDocument() { return patientDocument; }
    public void setPatientDocument(String patientDocument) { this.patientDocument = patientDocument; }
    public String getSupportFlags() { return supportFlags; }
    public void setSupportFlags(String supportFlags) { this.supportFlags = supportFlags; }
    public String getTeamNurse() { return teamNurse; }
    public void setTeamNurse(String teamNurse) { this.teamNurse = teamNurse; }
    public String getTeamNursingTechnician() { return teamNursingTechnician; }
    public void setTeamNursingTechnician(String teamNursingTechnician) { this.teamNursingTechnician = teamNursingTechnician; }
    public String getTeamDriver() { return teamDriver; }
    public void setTeamDriver(String teamDriver) { this.teamDriver = teamDriver; }
    public Instant getCommunicationAt() { return communicationAt; }
    public void setCommunicationAt(Instant communicationAt) { this.communicationAt = communicationAt; }
    public Instant getDepartureAt() { return departureAt; }
    public void setDepartureAt(Instant departureAt) { this.departureAt = departureAt; }
    public Instant getArrivalAt() { return arrivalAt; }
    public void setArrivalAt(Instant arrivalAt) { this.arrivalAt = arrivalAt; }
    public Instant getDepartureFromSceneAt() { return departureFromSceneAt; }
    public void setDepartureFromSceneAt(Instant departureFromSceneAt) { this.departureFromSceneAt = departureFromSceneAt; }
    public Instant getDestinationAt() { return destinationAt; }
    public void setDestinationAt(Instant destinationAt) { this.destinationAt = destinationAt; }
    public Instant getReturnAt() { return returnAt; }
    public void setReturnAt(Instant returnAt) { this.returnAt = returnAt; }
    public Instant getSamuBaseAt() { return samuBaseAt; }
    public void setSamuBaseAt(Instant samuBaseAt) { this.samuBaseAt = samuBaseAt; }
    public String getQtaFlags() { return qtaFlags; }
    public void setQtaFlags(String qtaFlags) { this.qtaFlags = qtaFlags; }
    public String getNatureFlags() { return natureFlags; }
    public void setNatureFlags(String natureFlags) { this.natureFlags = natureFlags; }
    public String getAntecedentFlags() { return antecedentFlags; }
    public void setAntecedentFlags(String antecedentFlags) { this.antecedentFlags = antecedentFlags; }
    public EmergencySeverity getPresumedSeverity() { return presumedSeverity; }
    public void setPresumedSeverity(EmergencySeverity presumedSeverity) { this.presumedSeverity = presumedSeverity; }
    public String getLocalAssessmentFlags() { return localAssessmentFlags; }
    public void setLocalAssessmentFlags(String localAssessmentFlags) { this.localAssessmentFlags = localAssessmentFlags; }
    public EmergencySeverity getConfirmedSeverity() { return confirmedSeverity; }
    public void setConfirmedSeverity(EmergencySeverity confirmedSeverity) { this.confirmedSeverity = confirmedSeverity; }
    public String getConsciousnessFlags() { return consciousnessFlags; }
    public void setConsciousnessFlags(String consciousnessFlags) { this.consciousnessFlags = consciousnessFlags; }
    public String getMotorFunctionFlags() { return motorFunctionFlags; }
    public void setMotorFunctionFlags(String motorFunctionFlags) { this.motorFunctionFlags = motorFunctionFlags; }
    public String getSkinMucosaFlags() { return skinMucosaFlags; }
    public void setSkinMucosaFlags(String skinMucosaFlags) { this.skinMucosaFlags = skinMucosaFlags; }
    public String getRespiratoryFlags() { return respiratoryFlags; }
    public void setRespiratoryFlags(String respiratoryFlags) { this.respiratoryFlags = respiratoryFlags; }
    public String getCardiovascularFlags() { return cardiovascularFlags; }
    public void setCardiovascularFlags(String cardiovascularFlags) { this.cardiovascularFlags = cardiovascularFlags; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public String getRequesterPhone() { return requesterPhone; }
    public void setRequesterPhone(String requesterPhone) { this.requesterPhone = requesterPhone; }
    public String getRequesterRelationship() { return requesterRelationship; }
    public void setRequesterRelationship(String requesterRelationship) { this.requesterRelationship = requesterRelationship; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getDoctorCrm() { return doctorCrm; }
    public void setDoctorCrm(String doctorCrm) { this.doctorCrm = doctorCrm; }
    public String getRegulatorName() { return regulatorName; }
    public void setRegulatorName(String regulatorName) { this.regulatorName = regulatorName; }
    public String getRegulatorContact() { return regulatorContact; }
    public void setRegulatorContact(String regulatorContact) { this.regulatorContact = regulatorContact; }
    public String getDigestiveFlags() { return digestiveFlags; }
    public void setDigestiveFlags(String digestiveFlags) { this.digestiveFlags = digestiveFlags; }
    public String getUrinaryFlags() { return urinaryFlags; }
    public void setUrinaryFlags(String urinaryFlags) { this.urinaryFlags = urinaryFlags; }
    public String getChiefComplaintFlags() { return chiefComplaintFlags; }
    public void setChiefComplaintFlags(String chiefComplaintFlags) { this.chiefComplaintFlags = chiefComplaintFlags; }
    public String getChiefComplaintDescription() { return chiefComplaintDescription; }
    public void setChiefComplaintDescription(String chiefComplaintDescription) { this.chiefComplaintDescription = chiefComplaintDescription; }
    public String getDiagnosisFlags() { return diagnosisFlags; }
    public void setDiagnosisFlags(String diagnosisFlags) { this.diagnosisFlags = diagnosisFlags; }
    public String getDiagnosisOther() { return diagnosisOther; }
    public void setDiagnosisOther(String diagnosisOther) { this.diagnosisOther = diagnosisOther; }
    public String getInterventions() { return interventions; }
    public void setInterventions(String interventions) { this.interventions = interventions; }
    public String getNursingEvolution() { return nursingEvolution; }
    public void setNursingEvolution(String nursingEvolution) { this.nursingEvolution = nursingEvolution; }
    public Boolean getHasPatientBelongings() { return hasPatientBelongings; }
    public void setHasPatientBelongings(Boolean hasPatientBelongings) { this.hasPatientBelongings = hasPatientBelongings; }
    public String getPatientBelongingsDescription() { return patientBelongingsDescription; }
    public void setPatientBelongingsDescription(String patientBelongingsDescription) { this.patientBelongingsDescription = patientBelongingsDescription; }
    public String getProcedureRespiratoryFlags() { return procedureRespiratoryFlags; }
    public void setProcedureRespiratoryFlags(String procedureRespiratoryFlags) { this.procedureRespiratoryFlags = procedureRespiratoryFlags; }
    public String getProcedureVenousFlags() { return procedureVenousFlags; }
    public void setProcedureVenousFlags(String procedureVenousFlags) { this.procedureVenousFlags = procedureVenousFlags; }
    public String getProcedureGeneralFlags() { return procedureGeneralFlags; }
    public void setProcedureGeneralFlags(String procedureGeneralFlags) { this.procedureGeneralFlags = procedureGeneralFlags; }
    public String getProcedureAdvancedFlags() { return procedureAdvancedFlags; }
    public void setProcedureAdvancedFlags(String procedureAdvancedFlags) { this.procedureAdvancedFlags = procedureAdvancedFlags; }
    public String getProcedureVentilationFlags() { return procedureVentilationFlags; }
    public void setProcedureVentilationFlags(String procedureVentilationFlags) { this.procedureVentilationFlags = procedureVentilationFlags; }
    public String getProcedureOtherText() { return procedureOtherText; }
    public void setProcedureOtherText(String procedureOtherText) { this.procedureOtherText = procedureOtherText; }
    public String getDestinationLabel() { return destinationLabel; }
    public void setDestinationLabel(String destinationLabel) { this.destinationLabel = destinationLabel; }
    public String getDestinationOther() { return destinationOther; }
    public void setDestinationOther(String destinationOther) { this.destinationOther = destinationOther; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Boolean getReleasedOnScene() { return releasedOnScene; }
    public void setReleasedOnScene(Boolean releasedOnScene) { this.releasedOnScene = releasedOnScene; }
    public Boolean getRefusedRemoval() { return refusedRemoval; }
    public void setRefusedRemoval(Boolean refusedRemoval) { this.refusedRemoval = refusedRemoval; }
    public Boolean getRefusedCare() { return refusedCare; }
    public void setRefusedCare(Boolean refusedCare) { this.refusedCare = refusedCare; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User reviewedBy) { this.reviewedBy = reviewedBy; }
    public EmergencyReviewDecision getReviewDecision() { return reviewDecision; }
    public void setReviewDecision(EmergencyReviewDecision reviewDecision) { this.reviewDecision = reviewDecision; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public User getLastUpdatedBy() { return lastUpdatedBy; }
    public void setLastUpdatedBy(User lastUpdatedBy) { this.lastUpdatedBy = lastUpdatedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
