package com.chronosflow.fraud.detector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafkaStreams;

@SpringBootApplication
@EnableKafkaStreams
public class ChronosFraudDetectorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChronosFraudDetectorApplication.class, args);
    }

}
