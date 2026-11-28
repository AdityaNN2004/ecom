package com.ecom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.entity.OrderItems;

public interface OrderItemRepository extends JpaRepository<OrderItems, Long> {

}
