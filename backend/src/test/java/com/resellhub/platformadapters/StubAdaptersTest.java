package com.resellhub.platformadapters;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.depop.DepopAdapter;
import com.resellhub.platformadapters.kleinanzeigen.KleinanzeigenAdapter;
import com.resellhub.platformadapters.vinted.VintedAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Vinted, Depop and Kleinanzeigen have no official listing API (spec/CLAUDE.md) - every method
 * on their adapters must throw NotImplementedException rather than silently doing nothing.
 */
class StubAdaptersTest {

	static Stream<PlatformAdapter> stubAdapters() {
		return Stream.of(new VintedAdapter(), new DepopAdapter(), new KleinanzeigenAdapter());
	}

	@ParameterizedTest
	@MethodSource("stubAdapters")
	void list_throwsNotImplemented(PlatformAdapter adapter) {
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).build();

		assertThatThrownBy(() -> adapter.list(artikel)).isInstanceOf(NotImplementedException.class);
	}

	@ParameterizedTest
	@MethodSource("stubAdapters")
	void update_throwsNotImplemented(PlatformAdapter adapter) {
		Artikel artikel = Artikel.builder().id(UUID.randomUUID()).build();
		PlattformListing listing = PlattformListing.builder().plattform(adapter.getPlattform()).build();

		assertThatThrownBy(() -> adapter.update(listing, artikel)).isInstanceOf(NotImplementedException.class);
	}

	@ParameterizedTest
	@MethodSource("stubAdapters")
	void delete_throwsNotImplemented(PlatformAdapter adapter) {
		PlattformListing listing = PlattformListing.builder().plattform(adapter.getPlattform()).build();

		assertThatThrownBy(() -> adapter.delete(listing)).isInstanceOf(NotImplementedException.class);
	}

	@ParameterizedTest
	@MethodSource("stubAdapters")
	void checkStatus_throwsNotImplemented(PlatformAdapter adapter) {
		PlattformListing listing = PlattformListing.builder().plattform(adapter.getPlattform()).build();

		assertThatThrownBy(() -> adapter.checkStatus(listing)).isInstanceOf(NotImplementedException.class);
	}

	@Test
	void eachStubAdapter_reportsItsOwnPlattform() {
		assertThat(new VintedAdapter().getPlattform()).isEqualTo(Plattform.VINTED);
		assertThat(new DepopAdapter().getPlattform()).isEqualTo(Plattform.DEPOP);
		assertThat(new KleinanzeigenAdapter().getPlattform()).isEqualTo(Plattform.KLEINANZEIGEN);
		assertThat(List.of(Plattform.VINTED, Plattform.DEPOP, Plattform.KLEINANZEIGEN)).hasSize(3);
	}
}
