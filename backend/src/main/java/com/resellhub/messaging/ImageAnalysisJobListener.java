package com.resellhub.messaging;

import com.resellhub.service.VisionAttributeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImageAnalysisJobListener {

	private final VisionAttributeService visionAttributeService;
	private final JobStatusService jobStatusService;

	@JmsListener(destination = ImageAnalysisJobProducerImpl.QUEUE)
	public void onMessage(String artikelId) {
		UUID id = UUID.fromString(artikelId);
		try {
			visionAttributeService.analyze(id);
			jobStatusService.markDone(id);
		} catch (Exception e) {
			log.error("Image analysis job failed for artikel {}", id, e);
			jobStatusService.markError(id, e.getMessage());
		}
	}
}
