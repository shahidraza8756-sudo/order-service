package com.ecommerce.order.kafka;

import com.ecommerce.order.event.InventoryReservationRequestedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishInventoryReservationRequest(
            InventoryReservationRequestedEvent event) {
        kafkaTemplate.send("inventory-requested-topic", event);
    }
}

