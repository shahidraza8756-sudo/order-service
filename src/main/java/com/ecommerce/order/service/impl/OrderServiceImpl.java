package com.ecommerce.order.service.impl;

import com.ecommerce.order.event.InventoryReservationRequestedEvent;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.entity.OrderItem;
import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.kafka.OrderEventProducer;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer producer;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderEventProducer producer) {
        this.orderRepository = orderRepository;
        this.producer = producer;
    }

    @Override
    @Transactional
    public Long createOrder(CreateOrderRequest request) {

        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Order order = new Order(request.getUserId(), OrderStatus.CREATED);

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {

            if (itemReq.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero");
            }

            BigDecimal itemTotal = itemReq.getPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));

            OrderItem item = new OrderItem(
                    itemReq.getProductId(),
                    itemReq.getQuantity(),
                    itemTotal,
                    order
            );

            order.getItems().add(item);
            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);

        // Save Order (Status = CREATED)
        Order savedOrder = orderRepository.save(order);

        // 🔥 Build Inventory Event from REQUEST (not entity)
        List<InventoryReservationRequestedEvent.Item> items =
                request.getItems()
                        .stream()
                        .map(item -> new InventoryReservationRequestedEvent.Item(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList();

        InventoryReservationRequestedEvent event =
                new InventoryReservationRequestedEvent(
                        savedOrder.getId(),
                        items
                );

        producer.publishInventoryReservationRequest(event);

        return savedOrder.getId();
    }


}
