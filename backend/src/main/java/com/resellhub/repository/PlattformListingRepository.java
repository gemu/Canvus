package com.resellhub.repository;

import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.PlattformListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlattformListingRepository extends JpaRepository<PlattformListing, UUID> {

	List<PlattformListing> findByArtikelId(UUID artikelId);

	List<PlattformListing> findByArtikelIdAndStatus(UUID artikelId, ListingStatus status);

	Optional<PlattformListing> findByExternalId(String externalId);
}
