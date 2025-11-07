package com.ra.project.repository;

import com.ra.project.entity.Order;
import com.ra.project.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>
{
    List<Order> findByOrderStatus(OrderStatus orderStatus);
}
