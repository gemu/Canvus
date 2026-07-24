package com.resellhub.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class AiClientConfig {

	@Bean
	public AiClient aiClient(AnthropicProperties properties) {
		if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
			log.warn("resellhub.anthropic.api-key is not set - running in AI mock mode "
					+ "(deterministic canned attributes/content/price, no network calls).");
			return new MockAiClient();
		}
		return new AnthropicAiClient(properties);
	}
}
