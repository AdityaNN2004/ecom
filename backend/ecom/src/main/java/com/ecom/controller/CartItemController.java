package com.ecom.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.ecom.dto.CartItemRequest;
import com.ecom.dto.CartItemResponse;
import com.ecom.service.CartItemService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartItemController {
	private final CartItemService cartItemService;
	@PostMapping
	public ResponseEntity<String> addToCart(Authentication authentication, @Valid @RequestBody CartItemRequest request){
		if(!cartItemService.addCartItem(authentication.getName(),request)) {
			return ResponseEntity.badRequest().body("Product out of stock or Product not found or User not found");
		}
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
	@DeleteMapping("/items/{productId}")
	public ResponseEntity<Void> removeFromCart(Authentication authentication,@PathVariable Long productId){
		boolean deleted = cartItemService.deleteCartItem(authentication.getName(),productId);
		return deleted ? ResponseEntity.noContent().build():ResponseEntity.notFound().build();
	}
	@GetMapping
	public ResponseEntity<List<CartItemResponse>> getCartItems(Authentication authentication){
		return  ResponseEntity.ok(cartItemService.getCart(authentication.getName()));
	}
}
