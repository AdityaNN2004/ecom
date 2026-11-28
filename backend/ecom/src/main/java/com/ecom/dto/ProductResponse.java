package com.ecom.dto;

import java.math.BigDecimal;

import com.ecom.entity.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@NoArgsConstructor
@AllArgsConstructor
@Setter@Getter@ToString
public class ProductResponse {
	private String id;
	@NotBlank
	private String name;
	private String description;
	@NotNull
	@DecimalMin(value = "0.01")
	private BigDecimal price;
	@NotNull
	@Min(0)
	private Integer stocks;
	@NotNull
	private ProductCategory category;
	private String imageUrl;
}
