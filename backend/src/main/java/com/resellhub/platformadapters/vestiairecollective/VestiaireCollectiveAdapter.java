package com.resellhub.platformadapters.vestiairecollective;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.PlatformAdapter;
import com.resellhub.platformadapters.PlatformNotActivatedException;
import org.springframework.stereotype.Component;

/**
 * Vestiaire Collective has an official Seller API for programmatic listing, but third-party
 * documentation ties it to seller approval / minimum volume (bulk feed from ~200 listings/month,
 * full API from ~1,000/month). This adapter is architecturally in place so wiring the real calls
 * in later is a small change, but every method fails clearly until Vestiaire seller approval is
 * confirmed - see spec/MVP-SPEC.md.
 */
@Component
public class VestiaireCollectiveAdapter implements PlatformAdapter {

	private static final String NOT_ACTIVATED_MESSAGE =
			"Vestiaire Collective adapter is prepared but not yet activated - pending seller API "
					+ "approval / minimum listing volume (see spec/CLAUDE.md Plattform-Realitaet)";

	@Override
	public Plattform getPlattform() {
		return Plattform.VESTIAIRE_COLLECTIVE;
	}

	@Override
	public PlattformListing list(Artikel artikel) {
		throw new PlatformNotActivatedException(Plattform.VESTIAIRE_COLLECTIVE, NOT_ACTIVATED_MESSAGE);
	}

	@Override
	public void update(PlattformListing listing, Artikel artikel) {
		throw new PlatformNotActivatedException(Plattform.VESTIAIRE_COLLECTIVE, NOT_ACTIVATED_MESSAGE);
	}

	@Override
	public void delete(PlattformListing listing) {
		throw new PlatformNotActivatedException(Plattform.VESTIAIRE_COLLECTIVE, NOT_ACTIVATED_MESSAGE);
	}

	@Override
	public ListingStatus checkStatus(PlattformListing listing) {
		throw new PlatformNotActivatedException(Plattform.VESTIAIRE_COLLECTIVE, NOT_ACTIVATED_MESSAGE);
	}
}
