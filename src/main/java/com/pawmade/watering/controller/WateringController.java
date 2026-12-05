package com.pawmade.watering.controller;

import com.pawmade.watering.dto.CreateWateringRequest;
import com.pawmade.watering.dto.GetWateringResponse;
import com.pawmade.watering.dto.WateringResponse;
import com.pawmade.watering.service.WateringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Arrosage d'une plante :
 * GET    /api/living/{livingId}/waterings               historique + prochain arrosage
 * POST   /api/living/{livingId}/waterings               { "wateredOn": "2026-12-05" } (201)
 * DELETE /api/living/{livingId}/waterings/{wateringId}  annuler un arrosage (204)
 */
@RestController
@RequestMapping("/api/living/{livingId}/waterings")
@RequiredArgsConstructor
public class WateringController {

    private final WateringService wateringService;

    @GetMapping
    public ResponseEntity<GetWateringResponse> findAll(@PathVariable Long livingId) {
        return ResponseEntity.ok(wateringService.findAll(livingId));
    }

    @PostMapping
    public ResponseEntity<WateringResponse> add(@PathVariable Long livingId,
                                                @Valid @RequestBody CreateWateringRequest request) {
        var watering = wateringService.add(livingId, request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(watering.id())
                .toUri();
        return ResponseEntity.created(location).body(watering);
    }

    @DeleteMapping("/{wateringId}")
    public ResponseEntity<Void> delete(@PathVariable Long livingId, @PathVariable Long wateringId) {
        wateringService.delete(livingId, wateringId);
        return ResponseEntity.noContent().build();
    }
}
