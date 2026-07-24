package com.resellhub.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ImageAnalysisJobProducerImpl implements ImageAnalysisJobProducer {

	public static final String QUEUE = "resellhub.image-analysis";

	private final JmsTemplate jmsTemplate;
	private final JobStatusService jobStatusService;

	@Override
	public void enqueue(UUID artikelId) {
		jobStatusService.markProcessing(artikelId);
		TransactionSync.runAfterCommit(() -> jmsTemplate.convertAndSend(QUEUE, artikelId.toString()));
	}
}
