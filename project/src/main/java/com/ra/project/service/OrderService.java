package com.ra.project.service;

import com.ra.project.dto.request.OrderRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.OrderResponse;
import com.ra.project.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    BaseResponse<OrderResponse> createOrder(OrderRequest orderRequest, String userEmail);
    BaseResponse<List<OrderResponse>> getOrders(OrderStatus status, String userEmail);
    BaseResponse<OrderResponse> getOrderDetail(Long orderId);
    BaseResponse<String> getOrderProgress(Long orderId);
    BaseResponse<String> cancelOrder(Long orderId);
}
