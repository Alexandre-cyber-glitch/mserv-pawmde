package com.pawmade.memory.controller;

import com.pawmade.memory.dto.GetMemoriesResponse;
import com.pawmade.memory.service.MemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * GET /api/memories?date=2026-12-13 : photos et entrées du journal du même
 * jour les années précédentes (date facultative : aujourd'hui par défaut).
 */
@RestController
@RequestMapping("/api/memories")
@RequiredArgsConstructor
public class MemoryController {

    private final MemoryService memoryService;

    @GetMapping
    public ResponseEntity<GetMemoriesResponse> find(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(memoryService.find(date == null ? LocalDate.now() : date));
    }
}
