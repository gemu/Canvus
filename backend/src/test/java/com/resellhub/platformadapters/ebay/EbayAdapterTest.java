package com.resellhub.platformadapters.ebay;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.Plattform;
import com.resellhub.platformadapters.PlatformNotConfiguredException;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EbayAdapterTest {

	@Test
	void getPlattform_returnsEbay() {
		EbayAdapter adapter = new EbayAdapter(WebClient.builder(), new EbayOAuthClient(WebClient.builder(), new EbayProperties()), new EbayProperties());

		assertThat(adapter.getPlattform()).isEqualTo(Plattform.EBAY);
	}

	@Test
	void list_throwsPlatformNotConfigured_whenCredentialsAreMissing() {
		EbayProperties properties = new EbayProperties();
		EbayOAuthClient oauthClient = new EbayOAuthClient(WebClient.builder(), properties);
		EbayAdapter adapter = new EbayAdapter(WebClient.builder(), oauthClient, properties);
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).title("Testartikel").build();

		assertThatThrownBy(() -> adapter.list(artikel))
				.isInstanceOf(PlatformNotConfiguredException.class)
				.hasMessageContaining("eBay credentials are not configured");
	}

	@Test
	void update_throwsPlatformNotConfigured_whenCredentialsAreMissing() {
		EbayProperties properties = new EbayProperties();
		EbayOAuthClient oauthClient = new EbayOAuthClient(WebClient.builder(), properties);
		EbayAdapter adapter = new EbayAdapter(WebClient.builder(), oauthClient, properties);
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).title("Testartikel").build();

		assertThatThrownBy(() -> adapter.update(
				com.resellhub.domain.PlattformListing.builder().plattform(Plattform.EBAY).build(), artikel))
				.isInstanceOf(PlatformNotConfiguredException.class);
	}
}
