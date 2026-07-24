package com.resellhub.dto;

import com.resellhub.domain.Condition;

import java.math.BigDecimal;

public record ArtikelUpdateRequest(
		String title,
		String description,
		String category,
		String brand,
		String color,
		String material,
		String size,
		String dimensions,
		Condition condition,
		BigDecimal price
) {
}
