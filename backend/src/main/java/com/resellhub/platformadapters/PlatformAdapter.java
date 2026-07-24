package com.resellhub.platformadapters;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;

/**
 * Shared contract for all platform integrations (eBay live, Vestiaire prepared, Vinted/Depop/
 * Kleinanzeigen stubbed). A new adapter must be pluggable here without touching sync-service or
 * the dashboard. Implementations throw {@link PlatformAdapterException} (or a subtype) on
 * failure - the caller decides how to record/report it; adapters never swallow errors silently.
 */
public interface PlatformAdapter {

	Plattform getPlattform();

	PlattformListing list(Artikel artikel);

	void update(PlattformListing listing, Artikel artikel);

	void delete(PlattformListing listing);

	ListingStatus checkStatus(PlattformListing listing);
}
