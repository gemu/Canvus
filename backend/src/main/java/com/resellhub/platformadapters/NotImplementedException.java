package com.resellhub.platformadapters;

import com.resellhub.domain.Plattform;

public class NotImplementedException extends PlatformAdapterException {

	public NotImplementedException(Plattform plattform, String message) {
		super(plattform, message);
	}
}
