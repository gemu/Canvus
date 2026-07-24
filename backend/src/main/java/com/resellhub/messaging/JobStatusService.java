package com.resellhub.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Lightweight job-status tracking in Redis so the frontend can poll upload/publish progress
 * (Bildverarbeitung / Publishing-Jobs / Status-Polling per Tech-Stack) without a JMS client.
 */
@Service
@RequiredArgsConstructor
public class JobStatusService {

	private static final Duration TTL = Duration.ofHours(1);

	private final StringRedisTemplate redisTemplate;

	public void markProcessing(UUID id) {
		redisTemplate.opsForValue().set(key(id), "PROCESSING", TTL);
	}

	public void markDone(UUID id) {
		redisTemplate.opsForValue().set(key(id), "DONE", TTL);
	}

	public void markError(UUID id, String message) {
		redisTemplate.opsForValue().set(key(id), "ERROR", TTL);
		if (message != null) {
			redisTemplate.opsForValue().set(errorKey(id), message, TTL);
		}
	}

	public Optional<String> getStatus(UUID id) {
		return Optional.ofNullable(redisTemplate.opsForValue().get(key(id)));
	}

	public Optional<String> getError(UUID id) {
		return Optional.ofNullable(redisTemplate.opsForValue().get(errorKey(id)));
	}

	private static String key(UUID id) {
		return "job-status:" + id;
	}

	private static String errorKey(UUID id) {
		return "job-status:" + id + ":error";
	}
}
