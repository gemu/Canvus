package com.resellhub.ai;

import com.resellhub.domain.Condition;

public record DetectedAttributes(
		String category,
		String brand,
		String color,
		String material,
		String size,
		String dimensions,
		Condition condition
) {
	public static DetectedAttributes empty() {
		return new DetectedAttributes(null, null, null, null, null, null, null);
	}
}
