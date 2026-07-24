package com.resellhub.service;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelBild;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.messaging.ImageAnalysisJobProducer;
import com.resellhub.repository.ArtikelBildRepository;
import com.resellhub.repository.ArtikelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Feature 1 (Bilder-Auswertung): stores uploaded images, creates a draft Artikel with the first
 * image marked primary, and enqueues async attribute detection - the draft exists immediately
 * even if AI analysis is still pending or fails ("Fehlerfall: Artikel wird trotzdem angelegt").
 */
@Service
@RequiredArgsConstructor
public class ImageIngestService {

	private final ArtikelRepository artikelRepository;
	private final ArtikelBildRepository artikelBildRepository;
	private final StorageService storageService;
	private final ImageAnalysisJobProducer imageAnalysisJobProducer;

	@Transactional
	public Artikel ingest(List<UploadedImage> images) {
		if (images == null || images.isEmpty()) {
			throw new IllegalArgumentException("At least one image is required");
		}

		Artikel artikel = artikelRepository.save(Artikel.builder().status(ArtikelStatus.DRAFT).build());

		for (int i = 0; i < images.size(); i++) {
			UploadedImage image = images.get(i);
			String key = storageService.upload(image.data(), image.contentType());
			artikelBildRepository.save(ArtikelBild.builder()
					.artikelId(artikel.getId())
					.originalUrl(key)
					.isPrimary(i == 0)
					.build());
		}

		imageAnalysisJobProducer.enqueue(artikel.getId());
		return artikel;
	}
}
