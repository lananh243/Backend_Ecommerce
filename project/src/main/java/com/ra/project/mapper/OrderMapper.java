package com.ra.project.mapper;

import com.ra.project.dto.response.OrderItemResponse;
import com.ra.project.dto.response.OrderResponse;
import com.ra.project.entity.Order;
import com.ra.project.entity.OrderItem;

import java.util.stream.Collectors;

public class OrderMapper {
    public static OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .totalPrice(order.getTotalPrice())
                .orderStatus(order.getOrderStatus())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .orderItems(order.getOrderItems().stream()
                        .map(OrderMapper::mapItem)
                        .collect(Collectors.toList()))
                .build();
    }

    private static OrderItemResponse mapItem(OrderItem item) {
        return OrderItemResponse.builder()
                .orderItemId(item.getOrderItemId())
                .productName(item.getProduct().getProductName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}
