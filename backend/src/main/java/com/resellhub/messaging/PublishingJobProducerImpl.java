package com.resellhub.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PublishingJobProducerImpl implements PublishingJobProducer {

	public static final String QUEUE = "resellhub.publishing";

	private final JmsTemplate jmsTemplate;
	private final JobStatusService jobStatusService;

	@Override
	public void enqueue(UUID listingId) {
		jobStatusService.markProcessing(listingId);
		TransactionSync.runAfterCommit(() -> jmsTemplate.convertAndSend(QUEUE, listingId.toString()));
	}
}
