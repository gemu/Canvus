package com.resellhub.ai;

import com.resellhub.domain.Condition;

import java.math.BigDecimal;
import java.util.List;

/**
 * Deterministic canned responses used when resellhub.anthropic.api-key is not configured, so the
 * upload -> draft -> content -> price -> listing pipeline is exercisable end-to-end without a
 * real Anthropic API key.
 */
public class MockAiClient implements AiClient {

	@Override
	public DetectedAttributes detectAttributes(List<ImageData> images) {
		if (images == null || images.isEmpty()) {
			return DetectedAttributes.empty();
		}
		return new DetectedAttributes(
				"Bekleidung",
				"Unbekannte Marke",
				"Schwarz",
				"Baumwollmischung",
				"M",
				"Länge ca. 70 cm, Breite ca. 50 cm",
				Condition.GOOD
		);
	}

	@Override
	public GeneratedListingContent generateContent(DetectedAttributes attributes) {
		return new GeneratedListingContent(regenerateTitle(attributes), regenerateDescription(attributes));
	}

	@Override
	public String regenerateTitle(DetectedAttributes attributes) {
		String brand = valueOrPlaceholder(attributes.brand(), "Marke");
		String category = valueOrPlaceholder(attributes.category(), "Artikel");
		String condition = attributes.condition() != null ? conditionLabel(attributes.condition()) : "gebraucht";
		String title = "%s %s - %s, Gr. %s".formatted(brand, category, condition, valueOrPlaceholder(attributes.size(), "-"));
		return title.length() > 80 ? title.substring(0, 80) : title;
	}

	@Override
	public String regenerateDescription(DetectedAttributes attributes) {
		return """
				Zustand: %s
				Maße: %s
				Material: %s
				Versand: [Versandhinweis einfügen]
				""".formatted(
				attributes.condition() != null ? conditionLabel(attributes.condition()) : "unbekannt",
				valueOrPlaceholder(attributes.dimensions(), "unbekannt"),
				valueOrPlaceholder(attributes.material(), "unbekannt")
		);
	}

	@Override
	public PriceSuggestion suggestPrice(DetectedAttributes attributes) {
		return new PriceSuggestion(BigDecimal.valueOf(15), BigDecimal.valueOf(35));
	}

	private static String valueOrPlaceholder(String value, String placeholder) {
		return (value == null || value.isBlank()) ? placeholder : value;
	}

	private static String conditionLabel(Condition condition) {
		return switch (condition) {
			case NEW -> "neu";
			case LIKE_NEW -> "wie neu";
			case GOOD -> "gut";
			case FAIR -> "in Ordnung";
			case POOR -> "gebraucht";
		};
	}
}
