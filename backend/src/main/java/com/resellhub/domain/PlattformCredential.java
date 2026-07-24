package com.resellhub.domain;

import com.resellhub.security.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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

/**
 * Stores per-platform credentials (e.g. eBay OAuth refresh token) as an encrypted JSON blob.
 * Single-user in v1, so no owning-user reference - one row per Plattform.
 */
@Entity
@Table(name = "plattform_credential")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlattformCredential {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, unique = true)
	private Plattform plattform;

	@Convert(converter = EncryptedStringConverter.class)
	@Column(name = "encrypted_credentials")
	private String encryptedCredentials;

	@Column(name = "updated_at")
	@Builder.Default
	private Instant updatedAt = Instant.now();
}
