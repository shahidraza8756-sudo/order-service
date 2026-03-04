package com.ecommerce.order.kafka;

import com.ecommerce.order.entity.Order;
import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.event.PaymentCompletedEvent;
import com.ecommerce.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentListener {
    private OrderRepository orderRepository;
    public PaymentListener(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    @KafkaListener(
            topics = "payment-completed-topic",
            containerFactory = "paymentCompletedFactory"
    )
    @Transactional
    public void handlePaymentCompleted(PaymentCompletedEvent event) {

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("SUCCESS".equalsIgnoreCase(event.getStatus())) {
            order.setStatus(OrderStatus.PAID);
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
        }

        orderRepository.save(order);

        System.out.println("Order updated after payment: " + order.getStatus());
    }

}
