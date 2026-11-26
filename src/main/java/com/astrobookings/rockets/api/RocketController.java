package com.astrobookings.rockets.api;

import com.astrobookings.rockets.domain.Rocket;
import com.astrobookings.rockets.services.RocketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rockets")
public class RocketController {
    private final RocketService rocketService;

    public RocketController(RocketService rocketService) {
        this.rocketService = rocketService;
    }

    @GetMapping
    public List<RocketResponse> getRockets() {
        return rocketService.getAllRockets().stream()
                .map(RocketResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<RocketResponse> createRocket(
            @Valid @RequestBody RocketRequest request) {
        Rocket rocket = rocketService.createRocket(toRocket("R-" + UUID.randomUUID(), request));
        return ResponseEntity.status(HttpStatus.CREATED).body(RocketResponse.from(rocket));
    }

    @PutMapping("/{id}")
    public RocketResponse updateRocket(
            @PathVariable String id,
            @Valid @RequestBody RocketRequest request) {
        Rocket rocket = rocketService.updateRocket(id, toRocket(id, request));
        return RocketResponse.from(rocket);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateRocket(@PathVariable String id) {
        rocketService.deleteRocket(id);
        return ResponseEntity.ok().build();
    }

    private Rocket toRocket(String id, RocketRequest request) {
        return new Rocket(
                id,
                request.name(),
                request.serialNumber(),
                request.capacity(),
                request.range(),
                request.status(),
                false);
    }
}
