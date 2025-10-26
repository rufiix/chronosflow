package com.chronosflow.ingestor.controller;

import com.chronosflow.common.dto.ClickEventDTO;
import com.chronosflow.ingestor.service.ClickEventProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/events")
public class ClickEventController {

    private final ClickEventProducer clickEventProducer;

    public ClickEventController(ClickEventProducer clickEventProducer) {
        this.clickEventProducer = clickEventProducer;
    }

    @PostMapping
    public Mono<ResponseEntity<Void>> receiveEvent(@RequestBody ClickEventDTO event) {
        return clickEventProducer.sendEvent(event)
                .then(Mono.just(ResponseEntity.status(HttpStatus.ACCEPTED).build()));
    }
}
