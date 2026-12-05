package com.pawmade.photo.controller;

import com.pawmade.photo.dto.GetPhotoPageResponse;
import com.pawmade.photo.dto.GetPhotoYearsResponse;
import com.pawmade.photo.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Toutes les photos :
 * GET /api/photos?livingId=&from=&to=&page=&size=   recherche "All photos" (paginée)
 * GET /api/photos/years                             années qui ont des photos
 * GET /api/photos/{id}/content                      le fichier image
 */
@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    /**
     * Tous les filtres sont facultatifs. Dates au format 2026-01-01 :
     * from inclus, to exclu (une année = from=2026-01-01&to=2027-01-01).
     */
    @GetMapping
    public ResponseEntity<GetPhotoPageResponse> search(
            @RequestParam(required = false) Long livingId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "60") int size) {
        return ResponseEntity.ok(photoService.search(
                livingId,
                from == null ? null : from.atStartOfDay(),
                to == null ? null : to.atStartOfDay(),
                page,
                size));
    }

    @GetMapping("/years")
    public ResponseEntity<GetPhotoYearsResponse> years() {
        return ResponseEntity.ok(photoService.years());
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> content(@PathVariable UUID id) {
        var content = photoService.loadContent(id);
        var type = content.contentType() != null ? MediaType.parseMediaType(content.contentType()) : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok().contentType(type).cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(content.resource());
    }
}
