package com.resellhub.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "resellhub.anthropic")
@Getter
@Setter
public class AnthropicProperties {

	private String apiKey;
	private String visionModel = "claude-sonnet-5";
	private String textModel = "claude-sonnet-5";
}
