package com.pawmade.living.controller;


import com.pawmade.living.dto.request.CreateLivingRequest;
import com.pawmade.living.dto.request.UpdateLivingRequest;
import com.pawmade.living.dto.response.GetLivingDetailResponse;
import com.pawmade.living.dto.response.GetLivingListResponse;
import com.pawmade.living.service.LivingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/living")
@RequiredArgsConstructor
public class LivingController {

    private final LivingService livingService;

    @GetMapping
    public ResponseEntity<GetLivingListResponse> findAll() {
        return ResponseEntity.ok((livingService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetLivingDetailResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(livingService.findById(id));
    }

    @PostMapping
    public ResponseEntity<GetLivingDetailResponse> create(@Valid @RequestBody CreateLivingRequest request) {
        var created = livingService.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.living().id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Supprime le living et toutes ses données (photos, pesées, soins). 204. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        livingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<GetLivingDetailResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateLivingRequest request) {
        return ResponseEntity.ok(livingService.update(id, request));
    }
}
