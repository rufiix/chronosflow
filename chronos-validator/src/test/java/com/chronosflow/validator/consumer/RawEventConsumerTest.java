package com.chronosflow.validator.consumer;

import com.chronosflow.common.dto.ClickEventDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class RawEventConsumerTest {

    @Mock
    private KafkaTemplate<String, ClickEventDTO> kafkaTemplate;

    @Captor
    private ArgumentCaptor<String> topicCaptor;

    @Captor
    private ArgumentCaptor<String> keyCaptor;

    @Captor
    private ArgumentCaptor<ClickEventDTO> eventCaptor;

    private RawEventConsumer consumer;

    private final String validatedTopic = "events.validated";
    private final String deadLetterTopic = "events.dead-letter";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        consumer = new RawEventConsumer(kafkaTemplate, validatedTopic, deadLetterTopic);
    }

    @Test
    void whenEventIsValid_thenSendToValidatedTopic() {
        ClickEventDTO event = new ClickEventDTO();
        event.setUserId("user123");
        event.setTargetUrl("https://example.com");

        consumer.consume(event);

        verify(kafkaTemplate).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());
        assertEquals(validatedTopic, topicCaptor.getValue());
        assertEquals(event.getEventId(), keyCaptor.getValue());
        assertEquals(event, eventCaptor.getValue());
    }

    @Test
    void whenEventIsInvalid_thenSendToDeadLetterTopic() {
        ClickEventDTO event = new ClickEventDTO();
        event.setUserId(null); // Invalid user ID
        event.setTargetUrl("https://example.com");

        consumer.consume(event);

        verify(kafkaTemplate).send(topicCaptor.capture(), keyCaptor.capture(), eventCaptor.capture());
        assertEquals(deadLetterTopic, topicCaptor.getValue());
        assertEquals(event.getEventId(), keyCaptor.getValue());
        assertEquals(event, eventCaptor.getValue());
    }
}
