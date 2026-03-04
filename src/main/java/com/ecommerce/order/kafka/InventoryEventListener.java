package com.ecommerce.order.kafka;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.event.InventoryReservedEvent;
import com.ecommerce.order.event.PaymentEventProducer;
import com.ecommerce.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class InventoryEventListener {

    private final OrderRepository orderRepository;
    private final PaymentEventProducer paymentEventProducer;

    public InventoryEventListener(OrderRepository orderRepository,
                                  PaymentEventProducer paymentEventProducer) {
        this.orderRepository = orderRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @KafkaListener(
            topics = "inventory-reserved-topic",
            containerFactory = "inventoryReservedFactory"
    )
    @Transactional
    public void handleInventoryReserved(InventoryReservedEvent event) {

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("RESERVED".equalsIgnoreCase(event.getStatus())) {

            // 1️⃣ Update status
            order.setStatus(OrderStatus.PAYMENT_PENDING);
            orderRepository.save(order);

            // 2️⃣ Publish PaymentRequestedEvent
            paymentEventProducer.sendPaymentRequest(order);

        } else {

            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }
}

