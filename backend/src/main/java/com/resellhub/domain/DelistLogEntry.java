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
@Table(name = "delist_log_entry")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DelistLogEntry {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@Column(name = "artikel_id", nullable = false)
	private UUID artikelId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Plattform plattform;

	@Column(name = "listing_id")
	private UUID listingId;

	@Column(name = "occurred_at")
	@Builder.Default
	private Instant occurredAt = Instant.now();

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private DelistResult result;

	private String message;
}
