package com.astrobookings.rockets.api;

import com.astrobookings.rockets.domain.RocketRange;
import com.astrobookings.rockets.domain.RocketStatus;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RocketRequest(
        @NotBlank(message = "Name is required")
        String name,

        @JsonAlias("serial_number")
        @JsonProperty("serial_number")
        @NotBlank(message = "Serial number is required")
        String serialNumber,

        @NotNull(message = "Capacity is required")
        Integer capacity,

        @NotNull(message = "Range is required")
        RocketRange range,

        @NotNull(message = "Status is required")
        RocketStatus status
) {
}
