package com.astrobookings.rockets.api;

import com.astrobookings.rockets.domain.Rocket;
import com.astrobookings.rockets.domain.RocketRange;
import com.astrobookings.rockets.domain.RocketStatus;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RocketResponse(
        String id,
        String name,
        @JsonProperty("serial_number")
        String serialNumber,
        int capacity,
        RocketRange range,
        RocketStatus status
) {
    public static RocketResponse from(Rocket rocket) {
        return new RocketResponse(
                rocket.id(),
                rocket.name(),
                rocket.serialNumber(),
                rocket.capacity(),
                rocket.range(),
                rocket.status());
    }
}
