package com.ra.project.mapper;

import com.ra.project.dto.response.CartItemResponse;
import com.ra.project.entity.CartItem;

import java.math.BigDecimal;

public class CartMapper {
    public static CartItemResponse toResponse(CartItem item) {
        return CartItemResponse.builder()
                .cartItemId(item.getCartItemId())
                .productId(item.getProduct().getProductId())
                .productName(item.getProduct().getProductName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .total(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .build();
    }
}
