package com.resellhub.ai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Base64ImageSource;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.ImageBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.TextBlock;
import com.anthropic.models.messages.TextBlockParam;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resellhub.domain.Condition;
import com.resellhub.exception.AiGenerationException;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Real Claude Vision + text implementation, wired in by {@link AiClientConfig} when
 * resellhub.anthropic.api-key is set. Prompts ask for strict JSON and responses are parsed
 * defensively - any failure degrades to empty attributes / a thrown AiGenerationException rather
 * than a partially-parsed result.
 */
@Slf4j
public class AnthropicAiClient implements AiClient {

	private static final Pattern CODE_FENCE = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)\\s*```");
	private static final long MAX_TOKENS = 1024L;

	private final AnthropicClient client;
	private final AnthropicProperties properties;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public AnthropicAiClient(AnthropicProperties properties) {
		this.properties = properties;
		this.client = AnthropicOkHttpClient.builder().apiKey(properties.getApiKey()).build();
	}

	@Override
	public DetectedAttributes detectAttributes(List<ImageData> images) {
		if (images == null || images.isEmpty()) {
			return DetectedAttributes.empty();
		}
		try {
			List<ContentBlockParam> content = new ArrayList<>();
			for (ImageData image : images) {
				String base64 = Base64.getEncoder().encodeToString(image.data());
				ImageBlockParam imageBlock = ImageBlockParam.builder()
						.source(Base64ImageSource.builder()
								.data(base64)
								.mediaType(Base64ImageSource.MediaType.of(image.mediaType()))
								.build())
						.build();
				content.add(ContentBlockParam.ofImage(imageBlock));
			}
			content.add(ContentBlockParam.ofText(TextBlockParam.builder().text(VISION_PROMPT).build()));

			MessageCreateParams params = MessageCreateParams.builder()
					.model(properties.getVisionModel())
					.maxTokens(MAX_TOKENS)
					.addUserMessageOfBlockParams(content)
					.build();

			Message response = client.messages().create(params);
			VisionResult result = objectMapper.readValue(extractJson(extractText(response)), VisionResult.class);
			return new DetectedAttributes(
					result.category(),
					result.brand(),
					result.color(),
					result.material(),
					result.size(),
					result.dimensions(),
					parseCondition(result.condition())
			);
		} catch (Exception e) {
			log.warn("Vision attribute detection failed - returning empty attributes for manual entry", e);
			return DetectedAttributes.empty();
		}
	}

	@Override
	public GeneratedListingContent generateContent(DetectedAttributes attributes) {
		return new GeneratedListingContent(regenerateTitle(attributes), regenerateDescription(attributes));
	}

	@Override
	public String regenerateTitle(DetectedAttributes attributes) {
		try {
			String prompt = TITLE_PROMPT.formatted(describeAttributes(attributes));
			return sendTextPrompt(prompt).strip();
		} catch (Exception e) {
			throw new AiGenerationException("Failed to generate title", e);
		}
	}

	@Override
	public String regenerateDescription(DetectedAttributes attributes) {
		try {
			String prompt = DESCRIPTION_PROMPT.formatted(describeAttributes(attributes));
			return sendTextPrompt(prompt).strip();
		} catch (Exception e) {
			throw new AiGenerationException("Failed to generate description", e);
		}
	}

	@Override
	public PriceSuggestion suggestPrice(DetectedAttributes attributes) {
		try {
			String prompt = PRICE_PROMPT.formatted(describeAttributes(attributes));
			PriceResult result = objectMapper.readValue(extractJson(sendTextPrompt(prompt)), PriceResult.class);
			return new PriceSuggestion(BigDecimal.valueOf(result.min()), BigDecimal.valueOf(result.max()));
		} catch (Exception e) {
			log.warn("Price suggestion failed - publishing without a suggested range", e);
			return new PriceSuggestion(null, null);
		}
	}

	private String sendTextPrompt(String prompt) {
		MessageCreateParams params = MessageCreateParams.builder()
				.model(properties.getTextModel())
				.maxTokens(MAX_TOKENS)
				.addUserMessage(prompt)
				.build();
		Message response = client.messages().create(params);
		return extractText(response);
	}

	private static String extractText(Message message) {
		return message.content().stream()
				.flatMap(block -> block.text().stream())
				.map(TextBlock::text)
				.collect(Collectors.joining("\n"));
	}

	private static String extractJson(String text) {
		Matcher matcher = CODE_FENCE.matcher(text);
		return matcher.find() ? matcher.group(1) : text.strip();
	}

	private static Condition parseCondition(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		try {
			return Condition.valueOf(raw.strip().toUpperCase());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static String describeAttributes(DetectedAttributes attributes) {
		return """
				Kategorie: %s
				Marke: %s
				Farbe: %s
				Material: %s
				Größe: %s
				Maße: %s
				Zustand: %s
				""".formatted(
				valueOrUnknown(attributes.category()),
				valueOrUnknown(attributes.brand()),
				valueOrUnknown(attributes.color()),
				valueOrUnknown(attributes.material()),
				valueOrUnknown(attributes.size()),
				valueOrUnknown(attributes.dimensions()),
				attributes.condition() != null ? attributes.condition().name() : "unbekannt"
		);
	}

	private static String valueOrUnknown(String value) {
		return (value == null || value.isBlank()) ? "unbekannt" : value;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record VisionResult(
			String category,
			String brand,
			String color,
			String material,
			String size,
			String dimensions,
			String condition
	) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PriceResult(double min, double max) {
	}

	private static final String VISION_PROMPT = """
			Analysiere die Bilder eines gebrauchten Artikels zum Weiterverkauf. Antworte AUSSCHLIESSLICH mit \
			einem JSON-Objekt (keine Erklärung, kein Markdown) mit genau diesen Feldern: \
			category, brand, color, material, size, dimensions, condition. \
			condition muss einer von NEW, LIKE_NEW, GOOD, FAIR, POOR sein. \
			Wenn ein Attribut nicht erkennbar ist, setze den Wert auf null.
			""";

	private static final String TITLE_PROMPT = """
			Erstelle einen SEO-optimierten Verkaufstitel (max. 80 Zeichen, eBay-Konvention: \
			Marke + Kategorie + Zustand + Besonderheiten) für folgenden Artikel. \
			Antworte NUR mit dem Titel, ohne Anführungszeichen oder Erklärung.

			%s
			""";

	private static final String DESCRIPTION_PROMPT = """
			Erstelle eine strukturierte Verkaufsbeschreibung für folgenden Artikel mit den Abschnitten \
			Zustand, Maße, Material und einem Versandhinweis-Platzhalter. Antworte NUR mit der \
			Beschreibung, ohne zusätzliche Erklärung.

			%s
			""";

	private static final String PRICE_PROMPT = """
			Schlage auf Basis von allgemeinem Wissen zu Wiederverkaufswerten (KEIN Live-Marktdatenabgleich) \
			eine grobe Preisspanne in Euro fuer folgenden Artikel vor. Antworte AUSSCHLIESSLICH mit einem \
			JSON-Objekt mit den Feldern min und max (Zahlen).

			%s
			""";
}
