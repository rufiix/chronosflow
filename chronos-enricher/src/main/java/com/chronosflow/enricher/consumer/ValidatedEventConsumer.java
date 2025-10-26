package com.chronosflow.enricher.consumer;

import com.chronosflow.common.dto.ClickEventDTO;
import com.chronosflow.common.dto.EnrichedEventDTO;
import com.chronosflow.enricher.service.EnrichmentService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ValidatedEventConsumer {

    private final EnrichmentService enrichmentService;
    private final KafkaTemplate<String, EnrichedEventDTO> kafkaTemplate;
    private final String outputTopic;

    public ValidatedEventConsumer(EnrichmentService enrichmentService,
                                  KafkaTemplate<String, EnrichedEventDTO> kafkaTemplate,
                                  @Value("${kafka.topic.output}") String outputTopic) {
        this.enrichmentService = enrichmentService;
        this.kafkaTemplate = kafkaTemplate;
        this.outputTopic = outputTopic;
    }

    @KafkaListener(topics = "${kafka.topic.input}")
    public void consume(ClickEventDTO event) {
        EnrichedEventDTO enrichedEvent = enrichmentService.enrich(event);
        kafkaTemplate.send(outputTopic, enrichedEvent.getEventId(), enrichedEvent);
    }
}
