package com.resellhub.web;

import com.resellhub.dto.EbayWebhookPayload;
import com.resellhub.service.SyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class EbayWebhookController {

	private final SyncService syncService;

	@PostMapping("/api/webhooks/ebay")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void handleWebhook(@RequestBody EbayWebhookPayload payload) {
		if (!"SOLD".equalsIgnoreCase(payload.status())) {
			log.debug("Ignoring eBay webhook with status {}", payload.status());
			return;
		}
		syncService.handleEbaySold(payload.listingExternalId());
	}
}
