package com.resellhub.service;

import com.resellhub.ai.AiClient;
import com.resellhub.ai.DetectedAttributes;
import com.resellhub.ai.ImageData;
import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelBild;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.repository.ArtikelBildRepository;
import com.resellhub.repository.ArtikelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Runs Claude Vision attribute detection for a draft Artikel's images, then hands the result to
 * ContentGenerationService to fill in title/description/price. Invoked asynchronously by the
 * image-analysis JMS listener after upload.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VisionAttributeService {

	private final ArtikelRepository artikelRepository;
	private final ArtikelBildRepository artikelBildRepository;
	private final StorageService storageService;
	private final AiClient aiClient;
	private final ContentGenerationService contentGenerationService;

	@Transactional
	public void analyze(UUID artikelId) {
		Artikel artikel = artikelRepository.findById(artikelId)
				.orElseThrow(() -> new ArtikelNotFoundException(artikelId));

		List<ArtikelBild> bilder = artikelBildRepository.findByArtikelId(artikelId);
		List<ImageData> images = bilder.stream()
				.map(bild -> new ImageData(storageService.download(bild.getOriginalUrl()), contentTypeFor(bild)))
				.toList();

		DetectedAttributes attributes = aiClient.detectAttributes(images);
		contentGenerationService.generateInitialContent(artikel, attributes);
	}

	private String contentTypeFor(ArtikelBild bild) {
		try {
			return storageService.contentType(bild.getOriginalUrl());
		} catch (Exception e) {
			log.warn("Could not read content type for image {}, defaulting to image/jpeg", bild.getId());
			return "image/jpeg";
		}
	}
}
