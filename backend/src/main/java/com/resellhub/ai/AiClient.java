package com.resellhub.ai;

import java.util.List;

/**
 * Wraps Claude Vision (attribute detection) and Claude text generation (SEO content + price
 * suggestion). {@link AiClientConfig} wires the real Anthropic-backed implementation when
 * resellhub.anthropic.api-key is set, otherwise a deterministic mock so the pipeline still runs.
 */
public interface AiClient {

	DetectedAttributes detectAttributes(List<ImageData> images);

	GeneratedListingContent generateContent(DetectedAttributes attributes);

	String regenerateTitle(DetectedAttributes attributes);

	String regenerateDescription(DetectedAttributes attributes);

	PriceSuggestion suggestPrice(DetectedAttributes attributes);
}
