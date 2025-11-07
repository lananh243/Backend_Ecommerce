package com.ra.project.controller;

import com.ra.project.dto.request.CartItemRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.CartItemResponse;
import com.ra.project.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    @Autowired
    private CartService cartService;

    @PostMapping("/{userId}/add")
    public BaseResponse<List<CartItemResponse>> addToCart(
            @PathVariable Long userId,
            @RequestBody CartItemRequest request) {
        return cartService.addToCart(userId, request);
    }

    @GetMapping("/{userId}")
    public BaseResponse<List<CartItemResponse>> getCart(@PathVariable Long userId) {
        return cartService.getCart(userId);
    }

    @PutMapping("/item/{cartItemId}")
    public BaseResponse<List<CartItemResponse>> updateQuantity(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        return cartService.updateQuantity(cartItemId, quantity);
    }

    @DeleteMapping("/item/{cartItemId}")
    public BaseResponse<String> removeCartItem(@PathVariable Long cartItemId) {
        return cartService.removeCartItem(cartItemId);
    }

    @DeleteMapping("/{userId}/clear")
    public BaseResponse<String> clearCart(@PathVariable Long userId) {
        return cartService.clearCart(userId);
    }
}
