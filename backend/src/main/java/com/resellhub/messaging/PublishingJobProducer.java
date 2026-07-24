package com.resellhub.messaging;

import java.util.UUID;

/**
 * Enqueues an async job to publish a PENDING PlattformListing via its platform adapter.
 * Implemented via ActiveMQ (JMS) - see the messaging package.
 */
public interface PublishingJobProducer {

	void enqueue(UUID listingId);
}
