package com.resellhub.platformadapters;

import com.resellhub.domain.Plattform;

public class PlatformNotActivatedException extends PlatformAdapterException {

	public PlatformNotActivatedException(Plattform plattform, String message) {
		super(plattform, message);
	}
}
