package com.ecommerce.order.event;

import com.ecommerce.order.entity.Order;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentRequest(Order order) {

        PaymentRequestedEvent event =
                new PaymentRequestedEvent(order.getId(), order.getTotalAmount());

        kafkaTemplate.send("payment-requested-topic", event);

        System.out.println("PaymentRequestedEvent sent for orderId: "
                + order.getId());
    }

}

