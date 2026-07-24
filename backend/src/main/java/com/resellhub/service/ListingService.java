package com.resellhub.service;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.messaging.PublishingJobProducer;
import com.resellhub.platformadapters.PlatformAdapterRegistry;
import com.resellhub.repository.ArtikelRepository;
import com.resellhub.repository.PlattformListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Feature 4 (Crosslisting): creates a PENDING listing synchronously so the dashboard has
 * something to show immediately, then publishes it asynchronously via the adapter (through the
 * publishing job queue - see messaging package).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ListingService {

	private final ArtikelRepository artikelRepository;
	private final PlattformListingRepository listingRepository;
	private final PlatformAdapterRegistry adapterRegistry;
	private final PublishingJobProducer publishingJobProducer;

	@Transactional
	public PlattformListing requestListing(UUID artikelId, Plattform plattform) {
		if (!artikelRepository.existsById(artikelId)) {
			throw new ArtikelNotFoundException(artikelId);
		}
		PlattformListing listing = listingRepository.save(PlattformListing.builder()
				.artikelId(artikelId)
				.plattform(plattform)
				.status(ListingStatus.PENDING)
				.build());
		publishingJobProducer.enqueue(listing.getId());
		return listing;
	}

	@Transactional
	public void publish(UUID listingId) {
		PlattformListing listing = listingRepository.findById(listingId)
				.orElseThrow(() -> new NoSuchElementException("Unknown listing: " + listingId));
		Artikel artikel = artikelRepository.findById(listing.getArtikelId())
				.orElseThrow(() -> new ArtikelNotFoundException(listing.getArtikelId()));

		try {
			PlattformListing created = adapterRegistry.get(listing.getPlattform()).list(artikel);
			listing.setExternalId(created.getExternalId());
			listing.setStatus(created.getStatus());
			listing.setListedAt(created.getListedAt());
			listing.setUrl(created.getUrl());
			listing.setLastError(null);
			artikel.setStatus(ArtikelStatus.ACTIVE);
			artikelRepository.save(artikel);
		} catch (Exception e) {
			log.warn("Failed to publish listing {} on {}: {}", listingId, listing.getPlattform(), e.getMessage());
			listing.setStatus(ListingStatus.ERROR);
			listing.setLastError(e.getMessage());
		}
		listingRepository.save(listing);
	}
}
