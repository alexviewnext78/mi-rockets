package com.astrobookings.rockets.domain;

import java.util.regex.Pattern;

public record Rocket(
        String id,
        String name,
        String serialNumber,
        int capacity,
        RocketRange range,
        RocketStatus status,
        boolean assignedToLaunch
) {
    private static final Pattern SAFE_TEXT_PATTERN =
            Pattern.compile("[A-Za-z0-9][A-Za-z0-9 ._-]*");

    public Rocket {
        id = validateRequiredText(id, "Rocket id");
        name = validateRequiredText(name, "Rocket name");
        serialNumber = validateRequiredText(serialNumber, "Serial number");
        validateCapacity(capacity);
        validateRange(range);
        validateStatus(status);
    }

    public Rocket withName(String newName) {
        return new Rocket(id, newName, serialNumber, capacity, range, status, assignedToLaunch);
    }

    public Rocket withSerialNumber(String newSerialNumber) {
        return new Rocket(id, name, newSerialNumber, capacity, range, status, assignedToLaunch);
    }

    public Rocket withCapacity(int newCapacity) {
        return new Rocket(id, name, serialNumber, newCapacity, range, status, assignedToLaunch);
    }

    public Rocket withRange(RocketRange newRange) {
        return new Rocket(id, name, serialNumber, capacity, newRange, status, assignedToLaunch);
    }

    public Rocket withStatus(RocketStatus newStatus) {
        return new Rocket(id, name, serialNumber, capacity, range, newStatus, assignedToLaunch);
    }

    public Rocket withAssignment(boolean assigned) {
        return new Rocket(id, name, serialNumber, capacity, range, status, assigned);
    }

    private static String validateRequiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new RocketValidationException(fieldName + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new RocketValidationException(fieldName + " is required");
        }
        if (!SAFE_TEXT_PATTERN.matcher(trimmed).matches()) {
            throw new RocketValidationException(fieldName + " contains unsupported characters");
        }
        return trimmed;
    }

    private static void validateCapacity(int capacity) {
        if (capacity < 1 || capacity > 9) {
            throw new RocketValidationException("Rocket capacity must be an integer from 1 to 9");
        }
    }

    private static void validateRange(RocketRange range) {
        if (range == null) {
            throw new RocketValidationException("Rocket range is required");
        }
    }

    private static void validateStatus(RocketStatus status) {
        if (status == null) {
            throw new RocketValidationException("Rocket status is required");
        }
    }
}
