package com.chronosflow.ingestor.service;

import com.chronosflow.common.dto.ClickEventDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ClickEventProducer {

    private final KafkaTemplate<String, ClickEventDTO> kafkaTemplate;
    private final String topic;

    public ClickEventProducer(KafkaTemplate<String, ClickEventDTO> kafkaTemplate,
                              @Value("${kafka.topic.raw-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public Mono<Void> sendEvent(ClickEventDTO event) {
        return Mono.fromFuture(kafkaTemplate.send(topic, event.getEventId(), event))
                   .then();
    }
}
