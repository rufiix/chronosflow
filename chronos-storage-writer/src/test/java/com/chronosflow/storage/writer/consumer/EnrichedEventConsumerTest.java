package com.chronosflow.storage.writer.consumer;

import com.chronosflow.common.dto.EnrichedEventDTO;
import com.chronosflow.storage.writer.document.EnrichedEventDocument;
import com.chronosflow.storage.writer.repository.EnrichedEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Optional;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
class EnrichedEventConsumerTest {

    @Container
    static final KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Container
    static final ElasticsearchContainer elasticsearch = new ElasticsearchContainer(DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.9.0"));

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.elasticsearch.uris", elasticsearch::getHttpHostAddress);
    }

    @Autowired
    private KafkaTemplate<String, EnrichedEventDTO> kafkaTemplate;

    @Autowired
    private EnrichedEventRepository repository;

    @Test
    void whenEventIsConsumed_thenItIsSavedToElasticsearch() {
        EnrichedEventDTO event = new EnrichedEventDTO();
        event.setEventId("test-event-1");
        event.setUserId("user123");
        event.setTargetUrl("https://example.com");

        kafkaTemplate.send("events.enriched", event.getEventId(), event);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            Optional<EnrichedEventDocument> doc = repository.findById(event.getEventId());
            assertTrue(doc.isPresent());
            assertEquals(event.getUserId(), doc.get().getUserId());
        });
    }
}
