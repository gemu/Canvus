package com.resellhub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plattform_listing")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlattformListing {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@Column(name = "artikel_id", nullable = false)
	private UUID artikelId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Plattform plattform;

	@Column(name = "external_id")
	private String externalId;

	@Enumerated(EnumType.STRING)
	@Builder.Default
	private ListingStatus status = ListingStatus.PENDING;

	@Column(name = "listed_at")
	private Instant listedAt;

	private String url;

	@Column(name = "last_error")
	private String lastError;
}
