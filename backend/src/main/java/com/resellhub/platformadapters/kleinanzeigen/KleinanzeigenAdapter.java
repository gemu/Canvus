package com.resellhub.platformadapters.kleinanzeigen;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.NotImplementedException;
import com.resellhub.platformadapters.PlatformAdapter;
import org.springframework.stereotype.Component;

/**
 * Kleinanzeigen has no official public API for listing creation - out of scope for v1
 * (spec/CLAUDE.md). Interface is implemented so a future adapter drops in without touching
 * sync-service/dashboard.
 */
@Component
public class KleinanzeigenAdapter implements PlatformAdapter {

	private static final String MESSAGE =
			"Kleinanzeigen has no official listing API - browser automation is out of scope for v1";

	@Override
	public Plattform getPlattform() {
		return Plattform.KLEINANZEIGEN;
	}

	@Override
	public PlattformListing list(Artikel artikel) {
		throw new NotImplementedException(Plattform.KLEINANZEIGEN, MESSAGE);
	}

	@Override
	public void update(PlattformListing listing, Artikel artikel) {
		throw new NotImplementedException(Plattform.KLEINANZEIGEN, MESSAGE);
	}

	@Override
	public void delete(PlattformListing listing) {
		throw new NotImplementedException(Plattform.KLEINANZEIGEN, MESSAGE);
	}

	@Override
	public ListingStatus checkStatus(PlattformListing listing) {
		throw new NotImplementedException(Plattform.KLEINANZEIGEN, MESSAGE);
	}
}
