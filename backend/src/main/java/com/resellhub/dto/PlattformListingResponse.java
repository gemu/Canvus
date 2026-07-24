package com.resellhub.dto;

import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;

import java.time.Instant;
import java.util.UUID;

public record PlattformListingResponse(
		UUID id,
		Plattform plattform,
		ListingStatus status,
		String externalId,
		String url,
		String lastError,
		Instant listedAt
) {
}
