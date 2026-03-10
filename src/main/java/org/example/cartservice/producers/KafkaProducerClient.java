package org.example.cartservice.producers;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// Same structure as your KafkaProducerClient in AuthenticationService
@Component
public class KafkaProducerClient {

    private KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerClient(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
    }
}
