package com.ecom.entity;

import java.math.BigDecimal;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter@Getter@ToString@NoArgsConstructor
@Entity
@AllArgsConstructor
public class Product extends BaseEntity{
	private String name;
	@Column(columnDefinition = "TEXT") // Allows unlimited text length
	private String description;
	private BigDecimal price;
	private Integer stocks;
	@Enumerated(EnumType.STRING)
	private ProductCategory category;
	@Column(length = 1000) // Increases URL limit from 255 to 1000 characters
	private String imageUrl;
	@Column(name="is_active")
	private Boolean isActive=true;
}
