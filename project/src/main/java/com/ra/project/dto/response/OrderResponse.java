package com.ra.project.dto.response;


import com.ra.project.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    private Integer orderId;
    private BigDecimal totalPrice;
    private OrderStatus orderStatus;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> orderItems;
}
