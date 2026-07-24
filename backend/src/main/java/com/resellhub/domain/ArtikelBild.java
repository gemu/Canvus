package com.resellhub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "artikel_bild")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtikelBild {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@Column(name = "artikel_id", nullable = false)
	private UUID artikelId;

	@Column(name = "original_url", nullable = false)
	private String originalUrl;

	@Column(name = "processed_url")
	private String processedUrl;

	@Column(name = "is_primary", nullable = false)
	@Builder.Default
	private boolean isPrimary = false;
}
