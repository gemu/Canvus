package com.resellhub.platformadapters;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlatformAdapterRegistryTest {

	@Test
	void get_returnsAdapterRegisteredForItsOwnPlattform() {
		PlatformAdapter ebay = new StubAdapter(Plattform.EBAY);
		PlatformAdapter vinted = new StubAdapter(Plattform.VINTED);
		PlatformAdapterRegistry registry = new PlatformAdapterRegistry(List.of(ebay, vinted));

		assertThat(registry.get(Plattform.EBAY)).isSameAs(ebay);
		assertThat(registry.get(Plattform.VINTED)).isSameAs(vinted);
	}

	@Test
	void get_throwsForUnregisteredPlattform() {
		PlatformAdapterRegistry registry = new PlatformAdapterRegistry(List.of(new StubAdapter(Plattform.EBAY)));

		assertThatThrownBy(() -> registry.get(Plattform.DEPOP))
				.isInstanceOf(PlatformAdapterException.class)
				.hasMessageContaining("DEPOP");
	}

	private static final class StubAdapter implements PlatformAdapter {
		private final Plattform plattform;

		private StubAdapter(Plattform plattform) {
			this.plattform = plattform;
		}

		@Override
		public Plattform getPlattform() {
			return plattform;
		}

		@Override
		public PlattformListing list(Artikel artikel) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void update(PlattformListing listing, Artikel artikel) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void delete(PlattformListing listing) {
			throw new UnsupportedOperationException();
		}

		@Override
		public ListingStatus checkStatus(PlattformListing listing) {
			throw new UnsupportedOperationException();
		}
	}
}
