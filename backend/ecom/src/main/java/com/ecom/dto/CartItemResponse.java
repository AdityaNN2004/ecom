package com.ecom.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
	private Long productId;
	private String productName;
	private String imageUrl;
	private int quantity;
	private BigDecimal unitPrice;
	private BigDecimal lineTotal;
}
