package com.resellhub.service;

import com.resellhub.ai.AiClient;
import com.resellhub.ai.DetectedAttributes;
import com.resellhub.ai.GeneratedListingContent;
import com.resellhub.ai.PriceSuggestion;
import com.resellhub.domain.Artikel;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.repository.ArtikelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Feature 2 (SEO-Titel/Beschreibung) and Feature 3 (Preisvorschlag): generates initial content
 * right after attribute detection, and supports regenerating title/description independently
 * without re-detecting attributes.
 */
@Service
@RequiredArgsConstructor
public class ContentGenerationService {

	private final ArtikelRepository artikelRepository;
	private final AiClient aiClient;

	@Transactional
	public void generateInitialContent(Artikel artikel, DetectedAttributes attributes) {
		applyAttributes(artikel, attributes);

		GeneratedListingContent content = aiClient.generateContent(attributes);
		artikel.setTitle(content.title());
		artikel.setDescription(content.description());

		PriceSuggestion suggestion = aiClient.suggestPrice(attributes);
		artikel.setPriceSuggestionMin(suggestion.min());
		artikel.setPriceSuggestionMax(suggestion.max());

		artikelRepository.save(artikel);
	}

	@Transactional
	public String regenerateTitle(UUID artikelId) {
		Artikel artikel = getOrThrow(artikelId);
		String title = aiClient.regenerateTitle(toAttributes(artikel));
		artikel.setTitle(title);
		artikelRepository.save(artikel);
		return title;
	}

	@Transactional
	public String regenerateDescription(UUID artikelId) {
		Artikel artikel = getOrThrow(artikelId);
		String description = aiClient.regenerateDescription(toAttributes(artikel));
		artikel.setDescription(description);
		artikelRepository.save(artikel);
		return description;
	}

	private void applyAttributes(Artikel artikel, DetectedAttributes attributes) {
		artikel.setCategory(attributes.category());
		artikel.setBrand(attributes.brand());
		artikel.setColor(attributes.color());
		artikel.setMaterial(attributes.material());
		artikel.setSize(attributes.size());
		artikel.setDimensions(attributes.dimensions());
		artikel.setCondition(attributes.condition());
	}

	private DetectedAttributes toAttributes(Artikel artikel) {
		return new DetectedAttributes(
				artikel.getCategory(),
				artikel.getBrand(),
				artikel.getColor(),
				artikel.getMaterial(),
				artikel.getSize(),
				artikel.getDimensions(),
				artikel.getCondition()
		);
	}

	private Artikel getOrThrow(UUID id) {
		return artikelRepository.findById(id).orElseThrow(() -> new ArtikelNotFoundException(id));
	}
}
