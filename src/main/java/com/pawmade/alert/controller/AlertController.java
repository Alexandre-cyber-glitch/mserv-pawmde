package com.pawmade.alert.controller;

import com.pawmade.alert.dto.GetAlertsResponse;
import com.pawmade.alert.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/alerts?days=365 : toutes les alertes (en retard + les [days]
 * prochains jours, entre 1 et 365), triées, avec les compteurs de la cloche.
 */
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<GetAlertsResponse> findAll(@RequestParam(defaultValue = "365") int days) {
        return ResponseEntity.ok(alertService.findAll(days));
    }
}
