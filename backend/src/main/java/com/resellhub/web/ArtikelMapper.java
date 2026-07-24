package com.resellhub.web;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelBild;
import com.resellhub.domain.PlattformListing;
import com.resellhub.dto.ArtikelBildResponse;
import com.resellhub.dto.ArtikelResponse;
import com.resellhub.dto.PlattformListingResponse;
import com.resellhub.repository.ArtikelBildRepository;
import com.resellhub.repository.PlattformListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ArtikelMapper {

	private final ArtikelBildRepository artikelBildRepository;
	private final PlattformListingRepository plattformListingRepository;

	public ArtikelResponse toResponse(Artikel artikel) {
		List<ArtikelBildResponse> images = artikelBildRepository.findByArtikelId(artikel.getId()).stream()
				.map(this::toResponse)
				.toList();
		List<PlattformListingResponse> listings = plattformListingRepository.findByArtikelId(artikel.getId()).stream()
				.map(ArtikelMapper::toResponse)
				.toList();

		return new ArtikelResponse(
				artikel.getId(),
				artikel.getTitle(),
				artikel.getDescription(),
				artikel.getCategory(),
				artikel.getBrand(),
				artikel.getColor(),
				artikel.getMaterial(),
				artikel.getSize(),
				artikel.getDimensions(),
				artikel.getCondition(),
				artikel.getPrice(),
				artikel.getPriceSuggestionMin(),
				artikel.getPriceSuggestionMax(),
				artikel.getStatus(),
				artikel.getCreatedAt(),
				images,
				listings
		);
	}

	private ArtikelBildResponse toResponse(ArtikelBild bild) {
		String url = "/api/artikel/%s/bilder/%s".formatted(bild.getArtikelId(), bild.getId());
		return new ArtikelBildResponse(bild.getId(), url, bild.isPrimary());
	}

	private static PlattformListingResponse toResponse(PlattformListing listing) {
		return new PlattformListingResponse(
				listing.getId(),
				listing.getPlattform(),
				listing.getStatus(),
				listing.getExternalId(),
				listing.getUrl(),
				listing.getLastError(),
				listing.getListedAt()
		);
	}
}
