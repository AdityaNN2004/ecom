package com.ecom.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecom.dto.OrderItemDto;
import com.ecom.dto.OrderResponse;
import com.ecom.dto.PlaceOrderRequest;
import com.ecom.entity.*;
import com.ecom.exception.AddressNotFoundException;
import com.ecom.exception.OrderNotFoundException;
import com.ecom.repository.AddressRepository;
import com.ecom.repository.OrderRepository;
import com.ecom.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final CartItemService cartItemService;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository; // ← New injection
    private final UserService userService;

    @Override
    public Optional<OrderResponse> placeOrder(PlaceOrderRequest request) {
        User user = userService.getCurrentUser();
        String email = user.getEmail();

        // 1. Verify address belongs to the user
        Address shippingAddress = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new AddressNotFoundException(request.addressId()));

        List<CartItem> cartItems = cartItemService.fetchCartItems(email);
        if (cartItems.isEmpty()) {
            return Optional.empty();
        }

        // 2. Lock every product row (in id order, to avoid deadlocks) and validate ALL stock
        List<CartItem> sortedItems = new ArrayList<>(cartItems);
        sortedItems.sort(Comparator.comparing((CartItem item) -> item.getProduct().getId()));
        List<Product> lockedProducts = new ArrayList<>();
        
        for (CartItem item : sortedItems) {
            Optional<Product> lockedOpt = productRepository.findByIdForUpdate(item.getProduct().getId());
            if (lockedOpt.isEmpty()) return Optional.empty();
            
            Product locked = lockedOpt.get();
            if (!Boolean.TRUE.equals(locked.getIsActive()) || locked.getStocks() == null || locked.getStocks() < item.getQuantity()) {
                return Optional.empty();
            }
            lockedProducts.add(locked);
        }

        // 3. Build the order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setShippingAddress(ShippingAddress.from(shippingAddress)); // ← SNAPSHOT here

        List<OrderItems> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (int i = 0; i < sortedItems.size(); i++) {
            CartItem item = sortedItems.get(i);
            Product product = lockedProducts.get(i);
            
            BigDecimal unitPrice = product.getPrice();
            BigDecimal subTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            
            orderItems.add(new OrderItems(product, item.getQuantity(), unitPrice, order, subTotal));
            totalPrice = totalPrice.add(subTotal);
            
            product.setStocks(product.getStocks() - item.getQuantity());
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalPrice);

        Order savedOrder = orderRepository.save(order);
        cartItemService.clearCart(email);

        return Optional.of(mapToOrderResponse(savedOrder));
    }

    private OrderResponse mapToOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderItems().stream()
                        .map(orderItem -> new OrderItemDto(
                                orderItem.getId(),
                                orderItem.getProduct().getId(),
                                orderItem.getProduct().getName(),      // <-- Add this
                                orderItem.getProduct().getImageUrl(),  // <-- Add this
                                orderItem.getQuantity(),
                                orderItem.getPrice(),
                                orderItem.getSubTotal()
                        )).toList(),
                order.getCreatedOn()
        );
    }
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        User user = userService.getCurrentUser();
        return orderRepository.findByUserIdOrderByCreatedOnDesc(user.getId())
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        User user = userService.getCurrentUser();
        return orderRepository.findByIdAndUserId(id, user.getId())
                .map(this::mapToOrderResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
    @Override
    public OrderResponse updateOrderStatus(Long id, OrderStatus status) {
        // Notice we use findById, not findByIdAndUserId, because admins can update ANY order
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
                
        order.setStatus(status);
        // Because the method is @Transactional, Hibernate will automatically save the change!
        
        return mapToOrderResponse(order);
    }
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrdersForAdmin() {
        // Make sure you have @EntityGraph(attributePaths = {"orderItems", "orderItems.product"}) in your repository!
        return orderRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedOn().compareTo(a.getCreatedOn())) // Newest first
                .map(this::mapToOrderResponse)
                .toList();
    }
    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        User user = userService.getCurrentUser();
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // 1. Validate that the order can be cancelled
        if (order.getStatus() == OrderStatus.SHIPPED || 
            order.getStatus() == OrderStatus.DELIVERED || 
            order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot cancel an order that is already " + order.getStatus());
        }

        // 2. Refund the stock
        for (OrderItems item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStocks(product.getStocks() + item.getQuantity());
            // (Assuming you are inside a transaction, Hibernate will automatically save this)
        }

        // 3. Update Status
        order.setStatus(OrderStatus.CANCELLED);
        
        return mapToOrderResponse(order);
    }
}