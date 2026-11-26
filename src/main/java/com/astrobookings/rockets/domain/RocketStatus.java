package com.astrobookings.rockets.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RocketStatus {
    ACTIVE,
    INACTIVE;

    @JsonCreator
    public static RocketStatus fromValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toUpperCase().replace(' ', '_')) {
            case "ACTIVE" -> ACTIVE;
            case "INACTIVE" -> INACTIVE;
            default -> throw new IllegalArgumentException("Status must be Active or Inactive");
        };
    }

    @JsonValue
    public String toValue() {
        return this == ACTIVE ? "Active" : "Inactive";
    }
}
