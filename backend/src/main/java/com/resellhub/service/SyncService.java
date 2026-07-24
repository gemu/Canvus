package com.resellhub.service;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.DelistLogEntry;
import com.resellhub.domain.DelistResult;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.PlattformListing;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.platformadapters.PlatformAdapterRegistry;
import com.resellhub.repository.ArtikelRepository;
import com.resellhub.repository.DelistLogEntryRepository;
import com.resellhub.repository.PlattformListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Feature 4 (Auto-Delist): reacts to an eBay "sold" webhook by marking the Artikel SOLD and
 * delisting it on every other active platform. Each attempt is logged (DelistLogEntry) and a
 * failure on one platform never blocks the others.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SyncService {

	private final ArtikelRepository artikelRepository;
	private final PlattformListingRepository listingRepository;
	private final PlatformAdapterRegistry adapterRegistry;
	private final DelistLogEntryRepository delistLogEntryRepository;

	@Transactional
	public void handleEbaySold(String ebayExternalId) {
		PlattformListing soldListing = listingRepository.findByExternalId(ebayExternalId)
				.orElseThrow(() -> new NoSuchElementException("Unknown eBay listing: " + ebayExternalId));
		soldListing.setStatus(ListingStatus.SOLD);
		listingRepository.save(soldListing);

		Artikel artikel = artikelRepository.findById(soldListing.getArtikelId())
				.orElseThrow(() -> new ArtikelNotFoundException(soldListing.getArtikelId()));
		artikel.setStatus(ArtikelStatus.SOLD);
		artikelRepository.save(artikel);

		for (PlattformListing listing : listingRepository.findByArtikelIdAndStatus(artikel.getId(), ListingStatus.ACTIVE)) {
			delistOne(artikel.getId(), listing);
		}
	}

	private void delistOne(UUID artikelId, PlattformListing listing) {
		try {
			adapterRegistry.get(listing.getPlattform()).delete(listing);
			listing.setStatus(ListingStatus.DELETED);
			listing.setLastError(null);
			listingRepository.save(listing);
			logAttempt(artikelId, listing, DelistResult.SUCCESS, null);
		} catch (Exception e) {
			log.warn("Failed to auto-delist artikel {} on {}: {}", artikelId, listing.getPlattform(), e.getMessage());
			listing.setLastError(e.getMessage());
			listingRepository.save(listing);
			logAttempt(artikelId, listing, DelistResult.ERROR, e.getMessage());
		}
	}

	private void logAttempt(UUID artikelId, PlattformListing listing, DelistResult result, String message) {
		delistLogEntryRepository.save(DelistLogEntry.builder()
				.artikelId(artikelId)
				.plattform(listing.getPlattform())
				.listingId(listing.getId())
				.result(result)
				.message(message)
				.build());
	}
}
