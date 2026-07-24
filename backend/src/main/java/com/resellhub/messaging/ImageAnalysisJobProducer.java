package com.resellhub.messaging;

import java.util.UUID;

/**
 * Enqueues an async job to run Claude Vision attribute detection + content/price generation for
 * a freshly-uploaded Artikel. Implemented via ActiveMQ (JMS) - see the messaging package.
 */
public interface ImageAnalysisJobProducer {

	void enqueue(UUID artikelId);
}
