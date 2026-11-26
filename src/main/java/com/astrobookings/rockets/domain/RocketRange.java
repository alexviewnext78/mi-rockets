package com.astrobookings.rockets.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RocketRange {
    EARTH_ORBIT,
    MOON,
    MARS;

    @JsonCreator
    public static RocketRange fromValue(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toUpperCase().replace(' ', '_')) {
            case "EARTH_ORBIT" -> EARTH_ORBIT;
            case "THE_MOON", "MOON" -> MOON;
            case "MARS" -> MARS;
            default -> throw new IllegalArgumentException(
                    "Range must be Earth orbit, The moon or Mars");
        };
    }

    @JsonValue
    public String toValue() {
        return switch (this) {
            case EARTH_ORBIT -> "Earth orbit";
            case MOON -> "The moon";
            case MARS -> "Mars";
        };
    }
}
