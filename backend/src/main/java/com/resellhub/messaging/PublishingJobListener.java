package com.resellhub.messaging;

import com.resellhub.service.ListingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PublishingJobListener {

	private final ListingService listingService;
	private final JobStatusService jobStatusService;

	@JmsListener(destination = PublishingJobProducerImpl.QUEUE)
	public void onMessage(String listingId) {
		UUID id = UUID.fromString(listingId);
		try {
			listingService.publish(id);
			jobStatusService.markDone(id);
		} catch (Exception e) {
			log.error("Publishing job failed for listing {}", id, e);
			jobStatusService.markError(id, e.getMessage());
		}
	}
}
