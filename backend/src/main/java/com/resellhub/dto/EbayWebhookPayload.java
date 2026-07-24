package com.resellhub.dto;

/**
 * Simplified webhook shape for the eBay "sold" notification. eBay's real Marketplace Account
 * Deletion / order notifications use signed, more elaborate payloads (Fulfillment API order
 * events) - this shape covers the sync-service acceptance criteria (mark sold, auto-delist
 * elsewhere) and is where real signature verification / payload parsing would be wired in once
 * eBay webhook credentials are configured.
 */
public record EbayWebhookPayload(String listingExternalId, String status) {
}
