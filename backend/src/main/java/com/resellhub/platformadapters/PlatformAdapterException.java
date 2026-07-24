package com.resellhub.platformadapters;

import com.resellhub.domain.Plattform;
import lombok.Getter;

@Getter
public class PlatformAdapterException extends RuntimeException {

	private final Plattform plattform;

	public PlatformAdapterException(Plattform plattform, String message) {
		this(plattform, message, null);
	}

	public PlatformAdapterException(Plattform plattform, String message, Throwable cause) {
		super(message, cause);
		this.plattform = plattform;
	}
}
