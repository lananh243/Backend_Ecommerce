package com.ra.project.mapper;

import com.ra.project.dto.response.CartItemResponse;
import com.ra.project.entity.CartItem;

import java.math.BigDecimal;

public class CartMapper {
    public static CartItemResponse toResponse(CartItem item) {
        int qty = item.getQuantity() != null ? item.getQuantity() : 0;
        BigDecimal price = item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO;

        return CartItemResponse.builder()
                .cartItemId(item.getCartItemId())
                .product(ProductMapper.toResponse(item.getProduct()))
                .quantity(qty)
                .total(price.multiply(BigDecimal.valueOf(qty)))
                .color(item.getColor())
                .size(item.getSize() )
                .build();
    }
}
