package com.pawmade.health.controller;

import com.pawmade.health.dto.GetHealthResponse;
import com.pawmade.health.dto.HealthEventResponse;
import com.pawmade.health.dto.SaveHealthEventRequest;
import com.pawmade.health.service.HealthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Carnet de santé d'un animal :
 * GET    /api/living/{livingId}/health                    rappels + historique
 * POST   /api/living/{livingId}/health/events             nouveau soin (201)
 * PUT    /api/living/{livingId}/health/events/{eventId}   modifier un soin
 * DELETE /api/living/{livingId}/health/events/{eventId}   supprimer un soin (204)
 */
@RestController
@RequestMapping("/api/living/{livingId}/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping
    public ResponseEntity<GetHealthResponse> findAll(@PathVariable Long livingId) {
        return ResponseEntity.ok(healthService.findAll(livingId));
    }

    @PostMapping("/events")
    public ResponseEntity<HealthEventResponse> add(@PathVariable Long livingId,
                                                   @Valid @RequestBody SaveHealthEventRequest request) {
        var event = healthService.add(livingId, request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(event.id())
                .toUri();
        return ResponseEntity.created(location).body(event);
    }

    @PutMapping("/events/{eventId}")
    public ResponseEntity<HealthEventResponse> update(@PathVariable Long livingId,
                                                      @PathVariable Long eventId,
                                                      @Valid @RequestBody SaveHealthEventRequest request) {
        return ResponseEntity.ok(healthService.update(livingId, eventId, request));
    }

    @DeleteMapping("/events/{eventId}")
    public ResponseEntity<Void> delete(@PathVariable Long livingId, @PathVariable Long eventId) {
        healthService.delete(livingId, eventId);
        return ResponseEntity.noContent().build();
    }
}
