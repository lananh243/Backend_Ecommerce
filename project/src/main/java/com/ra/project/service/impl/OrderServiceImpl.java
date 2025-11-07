package com.ra.project.service.impl;

import com.ra.project.dto.request.OrderItemRequest;
import com.ra.project.dto.request.OrderRequest;
import com.ra.project.dto.response.BaseResponse;
import com.ra.project.dto.response.OrderResponse;
import com.ra.project.entity.Order;
import com.ra.project.entity.OrderItem;
import com.ra.project.entity.Product;
import com.ra.project.entity.User;
import com.ra.project.enums.OrderStatus;
import com.ra.project.mapper.OrderMapper;
import com.ra.project.repository.OrderItemRepository;
import com.ra.project.repository.OrderRepository;
import com.ra.project.repository.ProductRepository;
import com.ra.project.repository.UserRepository;
import com.ra.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    public BaseResponse<OrderResponse> createOrder(OrderRequest orderRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        Order order = Order.builder()
                .user(user)
                .orderStatus(OrderStatus.PENDING)
                .shippingAddress(orderRequest.getShippingAddress())
                .createdAt(LocalDateTime.now())
                .build();

        orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemReq : orderRequest.getOrderItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

            BigDecimal itemPrice = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(itemPrice);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(itemPrice)
                    .build();

            orderItemRepository.save(orderItem);
        }

        order.setTotalPrice(total);
        orderRepository.save(order);

        return BaseResponse.success(200, "Tạo đơn hàng thành công", OrderMapper.toResponse(order));
    }

    @Override
    public BaseResponse<List<OrderResponse>> getOrders(OrderStatus status, String userEmail) {
        List<Order> orders = status == null
                ? orderRepository.findAll()
                : orderRepository.findByOrderStatus(status);

        return BaseResponse.success(200, "Danh sách đơn hàng",
                orders.stream().map(OrderMapper::toResponse).collect(Collectors.toList()));
    }

    @Override
    public BaseResponse<OrderResponse> getOrderDetail(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        return BaseResponse.success(200, "Chi tiết đơn hàng", OrderMapper.toResponse(order));
    }

    @Override
    public BaseResponse<String> getOrderProgress(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
        return BaseResponse.success(200, "Tiến độ đơn hàng", order.getOrderStatus().name());
    }

    @Override
    public BaseResponse<String> cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        return BaseResponse.success(200, "Đã hủy đơn hàng thành công", null);
    }
}
