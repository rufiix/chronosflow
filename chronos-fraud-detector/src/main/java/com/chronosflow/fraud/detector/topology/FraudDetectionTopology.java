package com.chronosflow.fraud.detector.topology;

import com.chronosflow.common.dto.EnrichedEventDTO;
import com.chronosflow.common.dto.FraudAlertDTO;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
public class FraudDetectionTopology {

    private final String inputTopic;
    private final String outputTopic;

    public FraudDetectionTopology(@Value("${kafka.topic.input}") String inputTopic,
                                  @Value("${kafka.topic.output}") String outputTopic) {
        this.inputTopic = inputTopic;
        this.outputTopic = outputTopic;
    }

    @Autowired
    public void buildTopology(StreamsBuilder streamsBuilder) {
        KStream<String, EnrichedEventDTO> stream = streamsBuilder.stream(inputTopic, Consumed.with(Serdes.String(), new org.springframework.kafka.support.serializer.JsonSerde<>(EnrichedEventDTO.class)));

        stream
            .map((key, value) -> new KeyValue<>(value.getIpAddress(), value))
            .groupByKey(Grouped.with(Serdes.String(), new org.springframework.kafka.support.serializer.JsonSerde<>(EnrichedEventDTO.class)))
            .windowedBy(TimeWindows.of(Duration.ofSeconds(10)))
            .count()
            .toStream()
            .filter((key, count) -> count > 20)
            .map((windowedKey, count) -> {
                FraudAlertDTO alert = new FraudAlertDTO(
                        UUID.randomUUID().toString(),
                        "HIGH_FREQUENCY_CLICKS",
                        "ipAddress",
                        windowedKey.key(),
                        count.intValue(),
                        Instant.ofEpochMilli(windowedKey.window().start()),
                        Instant.ofEpochMilli(windowedKey.window().end()),
                        Instant.now()
                );
                return new KeyValue<>(alert.getAlertId(), alert);
            })
            .to(outputTopic, Produced.with(Serdes.String(), new org.springframework.kafka.support.serializer.JsonSerde<>(FraudAlertDTO.class)));
    }
}
