package com.pawmade.weight.controller;

import com.pawmade.weight.dto.CreateWeightEntryRequest;
import com.pawmade.weight.dto.GetWeightHistoryResponse;
import com.pawmade.weight.dto.WeightEntryResponse;
import com.pawmade.weight.service.WeightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Suivi du poids d'un animal :
 * GET    /api/living/{livingId}/weights            historique (ancien -> récent)
 * POST   /api/living/{livingId}/weights            nouvelle pesée (201)
 * DELETE /api/living/{livingId}/weights/{entryId}  supprimer une pesée (204)
 */
@RestController
@RequestMapping("/api/living/{livingId}/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @GetMapping
    public ResponseEntity<GetWeightHistoryResponse> findAll(@PathVariable Long livingId) {
        return ResponseEntity.ok(weightService.findAll(livingId));
    }

    @PostMapping
    public ResponseEntity<WeightEntryResponse> add(@PathVariable Long livingId,
                                                   @Valid @RequestBody CreateWeightEntryRequest request) {
        var entry = weightService.add(livingId, request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(entry.id())
                .toUri();
        return ResponseEntity.created(location).body(entry);
    }

    @DeleteMapping("/{entryId}")
    public ResponseEntity<Void> delete(@PathVariable Long livingId, @PathVariable Long entryId) {
        weightService.delete(livingId, entryId);
        return ResponseEntity.noContent().build();
    }
}
