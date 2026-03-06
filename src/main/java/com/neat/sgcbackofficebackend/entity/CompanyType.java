package com.neat.sgcbackofficebackend.entity;

public enum CompanyType {
    OPERATOR('O'),
    PROVIDER('P');

    private final char code;

    CompanyType(char code) {
        this.code = code;
    }

    public char getCode() {
        return code;
    }

    public static CompanyType fromCode(char code) {
        for (CompanyType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid company type: " + code);
    }
}
