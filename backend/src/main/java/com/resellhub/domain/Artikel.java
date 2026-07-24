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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artikel")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Artikel {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	private String title;

	private String description;

	private String category;

	private String brand;

	private String color;

	private String material;

	private String size;

	private String dimensions;

	@Enumerated(EnumType.STRING)
	private Condition condition;

	@Column(precision = 10, scale = 2)
	private BigDecimal price;

	@Column(name = "price_suggestion_min", precision = 10, scale = 2)
	private BigDecimal priceSuggestionMin;

	@Column(name = "price_suggestion_max", precision = 10, scale = 2)
	private BigDecimal priceSuggestionMax;

	@Enumerated(EnumType.STRING)
	@Builder.Default
	private ArtikelStatus status = ArtikelStatus.DRAFT;

	@Column(name = "created_at", updatable = false)
	@Builder.Default
	private Instant createdAt = Instant.now();
}
