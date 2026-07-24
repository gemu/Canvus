package com.resellhub.platformadapters;

import com.resellhub.domain.Plattform;

public class PlatformNotConfiguredException extends PlatformAdapterException {

	public PlatformNotConfiguredException(Plattform plattform, String message) {
		super(plattform, message);
	}
}
