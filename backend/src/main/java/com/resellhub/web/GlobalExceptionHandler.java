package com.resellhub.web;

import com.resellhub.dto.ErrorResponse;
import com.resellhub.exception.AiGenerationException;
import com.resellhub.exception.ArtikelNotFoundException;
import com.resellhub.platformadapters.PlatformAdapterException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({ArtikelNotFoundException.class, NoSuchElementException.class})
	public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(PlatformAdapterException.class)
	public ResponseEntity<ErrorResponse> handlePlatformAdapter(PlatformAdapterException e) {
		log.warn("Platform adapter error ({}): {}", e.getPlattform(), e.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(AiGenerationException.class)
	public ResponseEntity<ErrorResponse> handleAiGeneration(AiGenerationException e) {
		log.warn("AI generation error: {}", e.getMessage());
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
		log.error("Unexpected error", e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ErrorResponse("An unexpected error occurred"));
	}
}
