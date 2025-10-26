package com.chronosflow.storage.writer.consumer;

import com.chronosflow.common.dto.EnrichedEventDTO;
import com.chronosflow.storage.writer.document.EnrichedEventDocument;
import com.chronosflow.storage.writer.repository.EnrichedEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrichedEventConsumer {

    private final EnrichedEventRepository repository;

    public EnrichedEventConsumer(EnrichedEventRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "${kafka.topic.input}", containerFactory = "kafkaListenerContainerFactory")
    public void consume(List<EnrichedEventDTO> events) {
        List<EnrichedEventDocument> documents = events.stream()
                .map(this::toDocument)
                .collect(Collectors.toList());
        repository.saveAll(documents);
    }

    private EnrichedEventDocument toDocument(EnrichedEventDTO dto) {
        EnrichedEventDocument doc = new EnrichedEventDocument();
        // Manual mapping for demonstration; consider MapStruct or similar in a real project
        doc.setEventId(dto.getEventId());
        doc.setUserId(dto.getUserId());
        doc.setTargetUrl(dto.getTargetUrl());
        doc.setTimestamp(dto.getTimestamp());
        doc.setAttributes(dto.getAttributes());
        doc.setGeolocation(dto.getGeolocation());
        doc.setParsedUserAgent(dto.getParsedUserAgent());
        return doc;
    }
}
