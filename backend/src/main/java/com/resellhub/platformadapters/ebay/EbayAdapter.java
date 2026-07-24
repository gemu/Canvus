package com.resellhub.platformadapters.ebay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.resellhub.domain.Artikel;
import com.resellhub.domain.Condition;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.PlatformAdapter;
import com.resellhub.platformadapters.PlatformAdapterException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Real integration against the eBay Sell Inventory API (OAuth2, offer creation, publish,
 * withdraw). Requires EBAY_CLIENT_ID/EBAY_CLIENT_SECRET/EBAY_REFRESH_TOKEN; without them
 * {@link EbayOAuthClient} throws PlatformNotConfiguredException before any network call is made.
 */
@Component
public class EbayAdapter implements PlatformAdapter {

	private final WebClient webClient;
	private final EbayOAuthClient oauthClient;
	private final EbayProperties properties;

	public EbayAdapter(WebClient.Builder webClientBuilder, EbayOAuthClient oauthClient, EbayProperties properties) {
		this.webClient = webClientBuilder.build();
		this.oauthClient = oauthClient;
		this.properties = properties;
	}

	@Override
	public Plattform getPlattform() {
		return Plattform.EBAY;
	}

	@Override
	public PlattformListing list(Artikel artikel) {
		String token = oauthClient.getAccessToken();
		String sku = "resellhub-" + artikel.getId();
		try {
			createOrReplaceInventoryItem(token, sku, artikel);
			String offerId = createOffer(token, sku, artikel);
			String listingId = publishOffer(token, offerId);
			return PlattformListing.builder()
					.artikelId(artikel.getId())
					.plattform(Plattform.EBAY)
					.externalId(offerId)
					.status(ListingStatus.ACTIVE)
					.listedAt(Instant.now())
					.url("https://www.ebay.com/itm/" + listingId)
					.build();
		} catch (WebClientResponseException e) {
			throw new PlatformAdapterException(Plattform.EBAY,
					"Failed to create eBay listing: " + e.getStatusCode(), e);
		}
	}

	@Override
	public void update(PlattformListing listing, Artikel artikel) {
		String token = oauthClient.getAccessToken();
		String sku = "resellhub-" + artikel.getId();
		try {
			createOrReplaceInventoryItem(token, sku, artikel);
			updateOffer(token, listing.getExternalId(), artikel);
		} catch (WebClientResponseException e) {
			throw new PlatformAdapterException(Plattform.EBAY,
					"Failed to update eBay listing: " + e.getStatusCode(), e);
		}
	}

	@Override
	public void delete(PlattformListing listing) {
		String token = oauthClient.getAccessToken();
		try {
			webClient.post()
					.uri(properties.baseUrl() + "/sell/inventory/v1/offer/{offerId}/withdraw", listing.getExternalId())
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
					.retrieve()
					.toBodilessEntity()
					.block();
		} catch (WebClientResponseException e) {
			throw new PlatformAdapterException(Plattform.EBAY,
					"Failed to withdraw eBay listing: " + e.getStatusCode(), e);
		}
	}

	@Override
	public ListingStatus checkStatus(PlattformListing listing) {
		String token = oauthClient.getAccessToken();
		try {
			OfferResponse response = webClient.get()
					.uri(properties.baseUrl() + "/sell/inventory/v1/offer/{offerId}", listing.getExternalId())
					.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
					.retrieve()
					.bodyToMono(OfferResponse.class)
					.block();
			if (response == null || response.status() == null) {
				return ListingStatus.ERROR;
			}
			return switch (response.status()) {
				case "PUBLISHED" -> ListingStatus.ACTIVE;
				case "ENDED", "WITHDRAWN" -> ListingStatus.DELETED;
				default -> ListingStatus.ERROR;
			};
		} catch (WebClientResponseException e) {
			return ListingStatus.ERROR;
		}
	}

	private void createOrReplaceInventoryItem(String token, String sku, Artikel artikel) {
		Map<String, Object> body = Map.of(
				"availability", Map.of("shipToLocationAvailability", Map.of("quantity", 1)),
				"condition", mapCondition(artikel.getCondition()),
				"product", Map.of(
						"title", truncate(artikel.getTitle(), 80),
						"description", artikel.getDescription() == null ? "" : artikel.getDescription()
				)
		);
		webClient.put()
				.uri(properties.baseUrl() + "/sell/inventory/v1/inventory_item/{sku}", sku)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.header("Content-Language", "en-US")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(body)
				.retrieve()
				.toBodilessEntity()
				.block();
	}

	private String createOffer(String token, String sku, Artikel artikel) {
		Map<String, Object> body = Map.of(
				"sku", sku,
				"marketplaceId", "EBAY_US",
				"format", "FIXED_PRICE",
				"availableQuantity", 1,
				"categoryId", "0",
				"listingDescription", artikel.getDescription() == null ? "" : artikel.getDescription(),
				"pricingSummary", Map.of("price", Map.of(
						"value", priceOrZero(artikel).toPlainString(),
						"currency", "USD"
				))
		);
		OfferCreateResponse response = webClient.post()
				.uri(properties.baseUrl() + "/sell/inventory/v1/offer")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.header("Content-Language", "en-US")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(body)
				.retrieve()
				.bodyToMono(OfferCreateResponse.class)
				.block();
		if (response == null || response.offerId() == null) {
			throw new PlatformAdapterException(Plattform.EBAY, "eBay offer creation returned no offerId");
		}
		return response.offerId();
	}

	private void updateOffer(String token, String offerId, Artikel artikel) {
		Map<String, Object> body = Map.of(
				"availableQuantity", 1,
				"listingDescription", artikel.getDescription() == null ? "" : artikel.getDescription(),
				"pricingSummary", Map.of("price", Map.of(
						"value", priceOrZero(artikel).toPlainString(),
						"currency", "USD"
				))
		);
		webClient.put()
				.uri(properties.baseUrl() + "/sell/inventory/v1/offer/{offerId}", offerId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.header("Content-Language", "en-US")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(body)
				.retrieve()
				.toBodilessEntity()
				.block();
	}

	private String publishOffer(String token, String offerId) {
		PublishResponse response = webClient.post()
				.uri(properties.baseUrl() + "/sell/inventory/v1/offer/{offerId}/publish", offerId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
				.retrieve()
				.bodyToMono(PublishResponse.class)
				.block();
		if (response == null || response.listingId() == null) {
			throw new PlatformAdapterException(Plattform.EBAY, "eBay publish returned no listingId");
		}
		return response.listingId();
	}

	private static BigDecimal priceOrZero(Artikel artikel) {
		return artikel.getPrice() != null ? artikel.getPrice() : BigDecimal.ZERO;
	}

	private static String mapCondition(Condition condition) {
		if (condition == null) {
			return "USED_GOOD";
		}
		return switch (condition) {
			case NEW -> "NEW";
			case LIKE_NEW -> "LIKE_NEW";
			case GOOD -> "USED_GOOD";
			case FAIR, POOR -> "USED_ACCEPTABLE";
		};
	}

	private static String truncate(String value, int max) {
		if (value == null) {
			return "";
		}
		return value.length() > max ? value.substring(0, max) : value;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record OfferCreateResponse(String offerId) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record PublishResponse(String listingId) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record OfferResponse(String status) {
	}
}
