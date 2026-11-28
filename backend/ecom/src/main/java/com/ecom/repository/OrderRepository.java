package com.ecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	 // Fetch all orders for a user, newest first, eagerly loading items and products
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product"})
    List<Order> findByUserIdOrderByCreatedOnDesc(Long userId);

    // Fetch a specific order for a user (prevents IDOR - users can't view others' orders)
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product"})
    Optional<Order> findByIdAndUserId(Long id, Long userId);
}
