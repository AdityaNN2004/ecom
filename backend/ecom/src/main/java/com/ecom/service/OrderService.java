package com.ecom.service;

import java.util.List;
import java.util.Optional;
import com.ecom.dto.OrderResponse;
import com.ecom.dto.PlaceOrderRequest;
import com.ecom.entity.OrderStatus;

public interface OrderService {
    Optional<OrderResponse> placeOrder(PlaceOrderRequest request); // ← Signature changed
    List<OrderResponse> getMyOrders();          // <-- NEW
    OrderResponse getOrderById(Long id);
	OrderResponse updateOrderStatus(Long id, OrderStatus status);
	List<OrderResponse> getAllOrdersForAdmin();
	OrderResponse cancelOrder(Long orderId);
}