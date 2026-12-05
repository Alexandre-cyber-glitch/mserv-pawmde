package com.pawmade.photo.controller;

import com.pawmade.living.dto.response.GetLivingDetailResponse;
import com.pawmade.living.service.LivingService;
import com.pawmade.photo.dto.GetGalleryResponse;
import com.pawmade.photo.dto.PhotoResponse;
import com.pawmade.photo.dto.SetPhotoRequest;
import com.pawmade.photo.service.PhotoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Photos d'un animal :
 * GET    /api/living/{livingId}/photos            sa galerie (récentes d'abord)
 * POST   /api/living/{livingId}/photos            ajouter une photo (multipart "file",
 *                                                 + "takenAt" facultatif, ex. 2026-05-01T14:30:00)
 * DELETE /api/living/{livingId}/photos/{photoId}  supprimer une photo (204)
 * PUT    /api/living/{livingId}/avatar | /cover   choisir l'avatar / la cover
 */
@RestController
@RequestMapping("/api/living/{livingId}")
@RequiredArgsConstructor
public class LivingPhotoController {

    private final LivingService livingService;
    private final PhotoService photoService;

    @GetMapping("/photos")
    public ResponseEntity<GetGalleryResponse> gallery(@PathVariable Long livingId) {
        return ResponseEntity.ok(photoService.findByLiving(livingId));
    }

    @PostMapping(path = "/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PhotoResponse> upload(
            @PathVariable Long livingId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "takenAt", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime takenAt) {
        var photo = photoService.upload(livingId, file, takenAt);
        return ResponseEntity.created(URI.create(photo.url())).body(photo);
    }

    @DeleteMapping("/photos/{photoId}")
    public ResponseEntity<Void> delete(@PathVariable Long livingId, @PathVariable UUID photoId) {
        photoService.delete(livingId, photoId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/avatar")
    public ResponseEntity<GetLivingDetailResponse> setAvatar(@PathVariable Long livingId, @Valid @RequestBody SetPhotoRequest request) {
        return ResponseEntity.ok(livingService.setAvatar(livingId, request.photoId()));
    }

    @PutMapping("/cover")
    public ResponseEntity<GetLivingDetailResponse> setCover(@PathVariable Long livingId, @Valid @RequestBody SetPhotoRequest request) {
        return ResponseEntity.ok(livingService.setCover(livingId, request.photoId()));
    }
}
