package com.resellhub.platformadapters.ebay;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "resellhub.ebay")
@Getter
@Setter
public class EbayProperties {

	private String clientId;
	private String clientSecret;
	private String redirectUri;
	private String env = "SANDBOX";
	private String refreshToken;

	public boolean isConfigured() {
		return notBlank(clientId) && notBlank(clientSecret) && notBlank(refreshToken);
	}

	public String baseUrl() {
		return "PRODUCTION".equalsIgnoreCase(env) ? "https://api.ebay.com" : "https://api.sandbox.ebay.com";
	}

	private static boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}
}
