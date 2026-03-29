package com.neat.sgcbackofficebackend.entity;

public enum ConfigIndicatorAction {
    YES('S'),
    NO('N'),
    INFORM('I'),
    BLOCK('B');

    private final char code;

    ConfigIndicatorAction(char code) {
        this.code = code;
    }

    public char getCode() {
        return code;
    }

    public boolean isCompatibleWith(ConfigIndicatorType type) {
        return switch (type) {
            case YES_NO -> this == YES || this == NO;
            case INFORM_BLOCK -> this == INFORM || this == BLOCK;
        };
    }

    public static ConfigIndicatorAction fromCode(char code) {
        for (ConfigIndicatorAction value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Invalid indicator action code: " + code);
    }
}
