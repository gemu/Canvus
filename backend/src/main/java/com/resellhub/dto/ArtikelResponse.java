package com.resellhub.dto;

import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.Condition;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ArtikelResponse(
		UUID id,
		String title,
		String description,
		String category,
		String brand,
		String color,
		String material,
		String size,
		String dimensions,
		Condition condition,
		BigDecimal price,
		BigDecimal priceSuggestionMin,
		BigDecimal priceSuggestionMax,
		ArtikelStatus status,
		Instant createdAt,
		List<ArtikelBildResponse> images,
		List<PlattformListingResponse> listings
) {
}
