package com.ra.project.controller;

import com.ra.project.dto.request.OrderRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.OrderResponse;
import com.ra.project.enums.OrderStatus;
import com.ra.project.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public BaseResponse<OrderResponse> createOrder(@RequestBody OrderRequest request, @RequestParam String email) {
        return orderService.createOrder(request, email);
    }

    @GetMapping
    public BaseResponse<List<OrderResponse>> getOrders(@RequestParam(required = false) OrderStatus status,
                                                       @RequestParam String email) {
        return orderService.getOrders(status, email);
    }

    @GetMapping("/{orderId}")
    public BaseResponse<OrderResponse> getOrderDetail(@PathVariable Long orderId) {
        return orderService.getOrderDetail(orderId);
    }

    @GetMapping("/{orderId}/progress")
    public BaseResponse<String> getOrderProgress(@PathVariable Long orderId) {
        return orderService.getOrderProgress(orderId);
    }

    @PutMapping("/{orderId}/cancel")
    public BaseResponse<String> cancelOrder(@PathVariable Long orderId) {
        return orderService.cancelOrder(orderId);
    }
}
