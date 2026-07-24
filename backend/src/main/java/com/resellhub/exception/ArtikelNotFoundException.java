package com.resellhub.exception;

import java.util.UUID;

public class ArtikelNotFoundException extends RuntimeException {

	public ArtikelNotFoundException(UUID id) {
		super("Artikel not found: " + id);
	}
}
