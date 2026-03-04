package com.ecommerce.order.service;


import com.ecommerce.order.dto.CreateOrderRequest;


public interface OrderService {

    Long createOrder(CreateOrderRequest request);
}

