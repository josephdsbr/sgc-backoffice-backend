package com.neat.sgcbackofficebackend.entity;

public enum ConfigIndicator {
    METADATA_INTEGRATION("Integração Metadados", ConfigIndicatorType.YES_NO),
    THERAPY_DIVERGES_FROM_INJUNCTION("Terapia escolhida diverge da liminar", ConfigIndicatorType.INFORM_BLOCK),
    EXCEEDED_INJUNCTION_SESSION_QUANTITY("Excedida quantidade de sessões liminar", ConfigIndicatorType.INFORM_BLOCK),
    EXCEEDED_SESSION_TIME("Excedido tempo da sessão", ConfigIndicatorType.INFORM_BLOCK),
    PROFESSIONAL_DIVERGES_FROM_INJUNCTION("Profissional diverge da liminar", ConfigIndicatorType.INFORM_BLOCK),
    LOCATION_DIVERGES_FROM_INJUNCTION("Local diverge da liminar", ConfigIndicatorType.INFORM_BLOCK),
    TIME_OVERLAP("Sobreposição de horários", ConfigIndicatorType.INFORM_BLOCK),
    CLOSING_DAY("Dia de fechamento", ConfigIndicatorType.INFORM_BLOCK),
    BENEFICIARY_BIOMETRY("Biometria Beneficiario", ConfigIndicatorType.YES_NO),
    COMPANION_BIOMETRY("Biometria Acompanhante", ConfigIndicatorType.YES_NO),
    PROFESSIONAL_BIOMETRY("Biometria Profissional", ConfigIndicatorType.YES_NO),
    ENABLE_CARE_WITHOUT_INJUNCTION("Habilitar atendimento sem liminar", ConfigIndicatorType.YES_NO),
    PROFESSIONAL_IN_PROGRESS_CONFLICT("Profissional com atendimento em andamento", ConfigIndicatorType.INFORM_BLOCK),
    BENEFICIARY_IN_PROGRESS_CONFLICT("Beneficiário com atendimento em andamento", ConfigIndicatorType.INFORM_BLOCK);

    private final String description;
    private final ConfigIndicatorType type;

    ConfigIndicator(String description, ConfigIndicatorType type) {
        this.description = description;
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public ConfigIndicatorType getType() {
        return type;
    }
}
