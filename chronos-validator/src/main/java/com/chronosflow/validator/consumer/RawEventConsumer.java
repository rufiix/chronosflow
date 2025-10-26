package com.chronosflow.validator.consumer;

import com.chronosflow.common.dto.ClickEventDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RawEventConsumer {

    private final KafkaTemplate<String, ClickEventDTO> kafkaTemplate;
    private final String validatedTopic;
    private final String deadLetterTopic;

    public RawEventConsumer(KafkaTemplate<String, ClickEventDTO> kafkaTemplate,
                            @Value("${kafka.topic.output-validated}") String validatedTopic,
                            @Value("${kafka.topic.output-dead-letter}") String deadLetterTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.validatedTopic = validatedTopic;
        this.deadLetterTopic = deadLetterTopic;
    }

    @KafkaListener(topics = "${kafka.topic.input}")
    public void consume(ClickEventDTO event) {
        if (isValid(event)) {
            kafkaTemplate.send(validatedTopic, event.getEventId(), event);
        } else {
            kafkaTemplate.send(deadLetterTopic, event.getEventId(), event);
        }
    }

    private boolean isValid(ClickEventDTO event) {
        return event.getUserId() != null && !event.getUserId().isBlank() &&
               event.getTargetUrl() != null && !event.getTargetUrl().isBlank();
    }
}
