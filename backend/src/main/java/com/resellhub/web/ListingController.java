package com.resellhub.web;

import com.resellhub.domain.PlattformListing;
import com.resellhub.dto.ListingRequest;
import com.resellhub.dto.PlattformListingResponse;
import com.resellhub.repository.PlattformListingRepository;
import com.resellhub.service.ListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ListingController {

	private final ListingService listingService;
	private final PlattformListingRepository plattformListingRepository;

	@PostMapping("/api/artikel/{id}/listings")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public PlattformListingResponse requestListing(@PathVariable UUID id, @RequestBody ListingRequest request) {
		return toResponse(listingService.requestListing(id, request.plattform()));
	}

	@GetMapping("/api/artikel/{id}/listings")
	public List<PlattformListingResponse> listings(@PathVariable UUID id) {
		return plattformListingRepository.findByArtikelId(id).stream()
				.map(ListingController::toResponse)
				.toList();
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
