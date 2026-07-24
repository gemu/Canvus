package com.resellhub.platformadapters.ebay;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.resellhub.domain.Plattform;
import com.resellhub.platformadapters.PlatformAdapterException;
import com.resellhub.platformadapters.PlatformNotConfiguredException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Exchanges eBay's OAuth2 refresh token for a short-lived access token, caching it until shortly
 * before expiry. Throws {@link PlatformNotConfiguredException} instead of calling out when no
 * eBay credentials are configured, so callers fail fast and clearly rather than hitting a 401.
 */
@Component
public class EbayOAuthClient {

	private static final String SCOPE = "https://api.ebay.com/oauth/api_scope/sell.inventory";

	private final WebClient webClient;
	private final EbayProperties properties;

	private volatile String cachedToken;
	private volatile Instant expiresAt = Instant.EPOCH;

	public EbayOAuthClient(WebClient.Builder webClientBuilder, EbayProperties properties) {
		this.webClient = webClientBuilder.build();
		this.properties = properties;
	}

	public synchronized String getAccessToken() {
		if (!properties.isConfigured()) {
			throw new PlatformNotConfiguredException(Plattform.EBAY,
					"eBay credentials are not configured (EBAY_CLIENT_ID/EBAY_CLIENT_SECRET/EBAY_REFRESH_TOKEN)");
		}
		if (cachedToken != null && Instant.now().isBefore(expiresAt)) {
			return cachedToken;
		}

		String credentials = Base64.getEncoder().encodeToString(
				(properties.getClientId() + ":" + properties.getClientSecret()).getBytes(StandardCharsets.UTF_8));

		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "refresh_token");
		form.add("refresh_token", properties.getRefreshToken());
		form.add("scope", SCOPE);

		try {
			TokenResponse response = webClient.post()
					.uri(properties.baseUrl() + "/identity/v1/oauth2/token")
					.header(HttpHeaders.AUTHORIZATION, "Basic " + credentials)
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(BodyInserters.fromFormData(form))
					.retrieve()
					.bodyToMono(TokenResponse.class)
					.block();

			if (response == null) {
				throw new PlatformAdapterException(Plattform.EBAY, "Empty token response from eBay");
			}
			cachedToken = response.accessToken();
			expiresAt = Instant.now().plusSeconds(Math.max(response.expiresIn() - 60, 0));
			return cachedToken;
		} catch (WebClientResponseException e) {
			throw new PlatformAdapterException(Plattform.EBAY,
					"eBay OAuth token request failed: " + e.getStatusCode(), e);
		}
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	private record TokenResponse(
			@JsonProperty("access_token") String accessToken,
			@JsonProperty("expires_in") long expiresIn
	) {
	}
}
