package com.resellhub.platformadapters.vestiairecollective;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.PlatformNotActivatedException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VestiaireCollectiveAdapterTest {

	private final VestiaireCollectiveAdapter adapter = new VestiaireCollectiveAdapter();

	@Test
	void getPlattform_returnsVestiaireCollective() {
		assertThat(adapter.getPlattform()).isEqualTo(Plattform.VESTIAIRE_COLLECTIVE);
	}

	@Test
	void list_throwsPlatformNotActivated() {
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).build();

		assertThatThrownBy(() -> adapter.list(artikel))
				.isInstanceOf(PlatformNotActivatedException.class);
	}

	@Test
	void update_throwsPlatformNotActivated() {
		PlattformListing listing = PlattformListing.builder().plattform(Plattform.VESTIAIRE_COLLECTIVE).build();
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).build();

		assertThatThrownBy(() -> adapter.update(listing, artikel))
				.isInstanceOf(PlatformNotActivatedException.class);
	}

	@Test
	void delete_throwsPlatformNotActivated() {
		PlattformListing listing = PlattformListing.builder().plattform(Plattform.VESTIAIRE_COLLECTIVE).build();

		assertThatThrownBy(() -> adapter.delete(listing))
				.isInstanceOf(PlatformNotActivatedException.class);
	}

	@Test
	void checkStatus_throwsPlatformNotActivated() {
		PlattformListing listing = PlattformListing.builder().plattform(Plattform.VESTIAIRE_COLLECTIVE).build();

		assertThatThrownBy(() -> adapter.checkStatus(listing))
				.isInstanceOf(PlatformNotActivatedException.class);
	}
}
