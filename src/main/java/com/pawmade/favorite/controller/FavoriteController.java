package com.pawmade.favorite.controller;

import com.pawmade.favorite.dto.FavoriteEntryResponse;
import com.pawmade.favorite.dto.GetFavoritesResponse;
import com.pawmade.favorite.dto.SaveFavoriteRequest;
import com.pawmade.favorite.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Journal des préférences d'un living :
 * GET    /api/living/{livingId}/favorites        journal + préférées actuelles, évolution, détestés
 * POST   /api/living/{livingId}/favorites        nouvelle entrée (201)
 * PUT    /api/living/{livingId}/favorites/{id}   modifier
 * DELETE /api/living/{livingId}/favorites/{id}   supprimer (204, les photos restent dans la galerie)
 */
@RestController
@RequestMapping("/api/living/{livingId}/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<GetFavoritesResponse> findAll(@PathVariable Long livingId) {
        return ResponseEntity.ok(favoriteService.findByLiving(livingId));
    }

    @PostMapping
    public ResponseEntity<FavoriteEntryResponse> create(@PathVariable Long livingId,
                                                        @Valid @RequestBody SaveFavoriteRequest request) {
        var entry = favoriteService.create(livingId, request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(entry.id()).toUri();
        return ResponseEntity.created(location).body(entry);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FavoriteEntryResponse> update(@PathVariable Long livingId, @PathVariable Long id,
                                                        @Valid @RequestBody SaveFavoriteRequest request) {
        return ResponseEntity.ok(favoriteService.update(livingId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long livingId, @PathVariable Long id) {
        favoriteService.delete(livingId, id);
        return ResponseEntity.noContent().build();
    }
}
