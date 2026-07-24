package com.resellhub.service;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.dto.ArtikelUpdateRequest;
import com.resellhub.dto.ArtikelUpdateResult;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.platformadapters.PlatformAdapterException;
import com.resellhub.platformadapters.PlatformAdapterRegistry;
import com.resellhub.repository.ArtikelRepository;
import com.resellhub.repository.PlattformListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Feature 5 (Artikel-Overview): CRUD for Artikel, fanning update()/delete() out across every
 * active PlattformListing. A failure on one platform is recorded and surfaced but never blocks
 * the others (spec/MVP-SPEC.md Feature 4 acceptance criteria).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArtikelService {

	private final ArtikelRepository artikelRepository;
	private final PlattformListingRepository listingRepository;
	private final PlatformAdapterRegistry adapterRegistry;

	public List<Artikel> findByFilters(ArtikelStatus status, Plattform plattform) {
		return artikelRepository.findByFilters(status, plattform);
	}

	public Artikel getOrThrow(UUID id) {
		return artikelRepository.findById(id).orElseThrow(() -> new ArtikelNotFoundException(id));
	}

	@Transactional
	public ArtikelUpdateResult update(UUID id, ArtikelUpdateRequest request) {
		Artikel artikel = getOrThrow(id);
		applyChanges(artikel, request);
		artikelRepository.save(artikel);

		Map<Plattform, String> failures = new LinkedHashMap<>();
		for (PlattformListing listing : listingRepository.findByArtikelIdAndStatus(id, ListingStatus.ACTIVE)) {
			try {
				adapterRegistry.get(listing.getPlattform()).update(listing, artikel);
				listing.setLastError(null);
			} catch (PlatformAdapterException e) {
				log.warn("Failed to update listing {} on {}: {}", listing.getId(), listing.getPlattform(), e.getMessage());
				listing.setLastError(e.getMessage());
				failures.put(listing.getPlattform(), e.getMessage());
			}
			listingRepository.save(listing);
		}
		return new ArtikelUpdateResult(artikel, failures);
	}

	@Transactional
	public Map<Plattform, String> delete(UUID id) {
		Artikel artikel = getOrThrow(id);
		Map<Plattform, String> failures = new LinkedHashMap<>();

		for (PlattformListing listing : listingRepository.findByArtikelId(id)) {
			if (listing.getStatus() == ListingStatus.ACTIVE) {
				try {
					adapterRegistry.get(listing.getPlattform()).delete(listing);
				} catch (PlatformAdapterException e) {
					log.warn("Failed to delete listing {} on {}: {}", listing.getId(), listing.getPlattform(), e.getMessage());
					failures.put(listing.getPlattform(), e.getMessage());
				}
			}
		}

		artikelRepository.delete(artikel);
		return failures;
	}

	private void applyChanges(Artikel artikel, ArtikelUpdateRequest request) {
		if (request.title() != null) {
			artikel.setTitle(request.title());
		}
		if (request.description() != null) {
			artikel.setDescription(request.description());
		}
		if (request.category() != null) {
			artikel.setCategory(request.category());
		}
		if (request.brand() != null) {
			artikel.setBrand(request.brand());
		}
		if (request.color() != null) {
			artikel.setColor(request.color());
		}
		if (request.material() != null) {
			artikel.setMaterial(request.material());
		}
		if (request.size() != null) {
			artikel.setSize(request.size());
		}
		if (request.dimensions() != null) {
			artikel.setDimensions(request.dimensions());
		}
		if (request.condition() != null) {
			artikel.setCondition(request.condition());
		}
		if (request.price() != null) {
			artikel.setPrice(request.price());
		}
	}
}
