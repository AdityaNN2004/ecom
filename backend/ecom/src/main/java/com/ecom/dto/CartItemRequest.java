package com.ecom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@Setter@Getter@ToString
@NoArgsConstructor
public class CartItemRequest {
	@NotNull
	private Long productId;
	@Min(1)
	private int quantity;
}
