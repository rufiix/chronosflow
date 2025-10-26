package com.chronosflow.query.api.controller;

import com.chronosflow.query.api.document.EnrichedEventDocument;
import com.chronosflow.query.api.repository.EnrichedEventRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
public class EventQueryController {

    private final EnrichedEventRepository repository;

    public EventQueryController(EnrichedEventRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/search")
    public ResponseEntity<List<EnrichedEventDocument>> searchEvents(@RequestParam String userId) {
        return ResponseEntity.ok(repository.findByUserId(userId));
    }
}
