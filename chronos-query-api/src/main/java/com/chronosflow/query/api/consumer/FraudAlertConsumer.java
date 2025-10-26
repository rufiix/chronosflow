package com.chronosflow.query.api.consumer;

import com.chronosflow.common.dto.FraudAlertDTO;
import com.chronosflow.query.api.websocket.FraudAlertWebSocketHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class FraudAlertConsumer {

    private final FraudAlertWebSocketHandler webSocketHandler;

    public FraudAlertConsumer(FraudAlertWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @KafkaListener(topics = "${kafka.topic.fraud-alerts}")
    public void consume(FraudAlertDTO alert) {
        webSocketHandler.sendAlert(alert);
    }
}
