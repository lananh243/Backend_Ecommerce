package com.ra.project.service;

import com.ra.project.dto.request.CartItemRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.CartItemResponse;

import java.util.List;

public interface CartService {
    BaseResponse<List<CartItemResponse>> addToCart(Long userId, CartItemRequest request);
    BaseResponse<List<CartItemResponse>> getCart(Long userId);
    BaseResponse<List<CartItemResponse>> updateQuantity(Long cartItemId, Integer quantity);
    BaseResponse<String> removeCartItem(Long cartItemId);
    BaseResponse<String> clearCart(Long userId);
}
