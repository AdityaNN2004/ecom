package com.ecom.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecom.dto.CartItemRequest;
import com.ecom.dto.CartItemResponse;
import com.ecom.entity.CartItem;
import com.ecom.entity.Product;
import com.ecom.entity.User;
import com.ecom.repository.CartItemRepository;
import com.ecom.repository.ProductRepository;
import com.ecom.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
@Transactional
public class CartItemServiceImpl implements CartItemService {
	private final CartItemRepository cartItemRepository; 
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	@Override
	public boolean addCartItem(String userId, CartItemRequest request) {
		if (request.getQuantity() <= 0 || request.getProductId() == null) return false;
		Optional<Product> productOpt = productRepository.findById(request.getProductId());
		if(productOpt.isEmpty())
			return false;
		Product product = productOpt.get();
		if (!Boolean.TRUE.equals(product.getIsActive()) || product.getStocks() == null || product.getStocks()<request.getQuantity())
			return false;
		Optional<User> userOpt= userRepository.findByEmail(userId);
		if(userOpt.isEmpty())
			return false;
		User user = userOpt.get();
		CartItem existingCartItem = cartItemRepository.findByUserAndProduct(user,product);
		if(existingCartItem!=null) {
			int newQuantity = existingCartItem.getQuantity() + request.getQuantity();
			if (product.getStocks() < newQuantity) return false;
			existingCartItem.setQuantity(newQuantity);
			existingCartItem.setPrice(product.getPrice());
			cartItemRepository.save(existingCartItem);
		}else {
			CartItem newCartItem = new CartItem();
			newCartItem.setUser(user);
			newCartItem.setProduct(product);
			newCartItem.setQuantity(request.getQuantity());
			newCartItem.setPrice(product.getPrice());
			cartItemRepository.save(newCartItem);
		}
		return true;
	}
	@Override
	public boolean deleteCartItem(String userId, Long productId) {
	    Optional<Product> productOpt = productRepository.findById(productId);
	    Optional<User> userOpt = userRepository.findByEmail(userId);
	    if(userOpt.isPresent() && productOpt.isPresent()) {
	    	cartItemRepository.deleteByUserAndProduct(userOpt.get(), productOpt.get());
	    	return true;
	    }
	    return false;
	}
	@Override
	public List<CartItem> fetchCartItems(String userId) {
	    return userRepository.findByEmail(userId)
	            .map(cartItemRepository::findByUser)
	            .orElseGet(List::of);
	}
	@Override
	public List<CartItemResponse> getCart(String userId) {
		return fetchCartItems(userId).stream()
				.map(item -> {
					Product product = item.getProduct();
					BigDecimal unitPrice = product.getPrice();   // always the live price
					return new CartItemResponse(
							product.getId(),
							product.getName(),
							product.getImageUrl(),
							item.getQuantity(),
							unitPrice,
							unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())));
				})
				.toList();
	}
	@Override
	public void clearCart(String userId) {
		userRepository.findByEmail(userId).ifPresent(user->cartItemRepository.deleteByUser(user));
	}


}
