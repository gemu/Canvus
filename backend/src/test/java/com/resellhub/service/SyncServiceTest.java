package com.resellhub.service;

import com.resellhub.domain.Artikel;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.DelistLogEntry;
import com.resellhub.domain.DelistResult;
import com.resellhub.domain.ListingStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.domain.PlattformListing;
import com.resellhub.platformadapters.PlatformAdapter;
import com.resellhub.platformadapters.PlatformAdapterRegistry;
import com.resellhub.repository.ArtikelRepository;
import com.resellhub.repository.DelistLogEntryRepository;
import com.resellhub.repository.PlattformListingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SyncServiceTest {

	@Mock
	private ArtikelRepository artikelRepository;
	@Mock
	private PlattformListingRepository listingRepository;
	@Mock
	private PlatformAdapterRegistry adapterRegistry;
	@Mock
	private DelistLogEntryRepository delistLogEntryRepository;
	@Mock
	private PlatformAdapter vintedAdapter;
	@Mock
	private PlatformAdapter depopAdapter;

	@InjectMocks
	private SyncService syncService;

	@Test
	void handleEbaySold_marksArtikelAndListingSold_andDelistsOtherActivePlatforms_evenIfOneFails() {
		UUID artikelId = UUID.randomUUID();
		String ebayExternalId = "ebay-offer-123";

		PlattformListing ebayListing = PlattformListing.builder()
				.id(UUID.randomUUID()).artikelId(artikelId).plattform(Plattform.EBAY)
				.externalId(ebayExternalId).status(ListingStatus.ACTIVE).build();
		PlattformListing vintedListing = PlattformListing.builder()
				.id(UUID.randomUUID()).artikelId(artikelId).plattform(Plattform.VINTED)
				.status(ListingStatus.ACTIVE).build();
		PlattformListing depopListing = PlattformListing.builder()
				.id(UUID.randomUUID()).artikelId(artikelId).plattform(Plattform.DEPOP)
				.status(ListingStatus.ACTIVE).build();
		Artikel artikel = Artikel.builder().id(artikelId).status(ArtikelStatus.ACTIVE).build();

		when(listingRepository.findByExternalId(ebayExternalId)).thenReturn(Optional.of(ebayListing));
		when(artikelRepository.findById(artikelId)).thenReturn(Optional.of(artikel));
		when(listingRepository.findByArtikelIdAndStatus(artikelId, ListingStatus.ACTIVE))
				.thenReturn(List.of(vintedListing, depopListing));
		when(adapterRegistry.get(Plattform.VINTED)).thenReturn(vintedAdapter);
		when(adapterRegistry.get(Plattform.DEPOP)).thenReturn(depopAdapter);

		doThrow(new RuntimeException("Vinted API down")).when(vintedAdapter).delete(vintedListing);
		doNothing().when(depopAdapter).delete(depopListing);

		syncService.handleEbaySold(ebayExternalId);

		assertThat(artikel.getStatus()).isEqualTo(ArtikelStatus.SOLD);
		assertThat(ebayListing.getStatus()).isEqualTo(ListingStatus.SOLD);

		// Vinted delist failed -> listing stays as-is with the error recorded, but that must not
		// have stopped Depop from being processed.
		assertThat(vintedListing.getStatus()).isEqualTo(ListingStatus.ACTIVE);
		assertThat(vintedListing.getLastError()).contains("Vinted API down");
		assertThat(depopListing.getStatus()).isEqualTo(ListingStatus.DELETED);

		verify(vintedAdapter).delete(vintedListing);
		verify(depopAdapter).delete(depopListing);

		ArgumentCaptor<DelistLogEntry> logCaptor = ArgumentCaptor.forClass(DelistLogEntry.class);
		verify(delistLogEntryRepository, times(2)).save(logCaptor.capture());

		List<DelistLogEntry> logs = logCaptor.getAllValues();
		assertThat(logs).anySatisfy(entry -> {
			assertThat(entry.getPlattform()).isEqualTo(Plattform.VINTED);
			assertThat(entry.getResult()).isEqualTo(DelistResult.ERROR);
			assertThat(entry.getMessage()).contains("Vinted API down");
		});
		assertThat(logs).anySatisfy(entry -> {
			assertThat(entry.getPlattform()).isEqualTo(Plattform.DEPOP);
			assertThat(entry.getResult()).isEqualTo(DelistResult.SUCCESS);
		});
	}

	@Test
	void handleEbaySold_throws_whenExternalIdUnknown() {
		when(listingRepository.findByExternalId("missing")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> syncService.handleEbaySold("missing"))
				.isInstanceOf(NoSuchElementException.class);
	}

	@Test
	void handleEbaySold_doesNotTouchOtherPlatforms_whenNoneAreActive() {
		UUID artikelId = UUID.randomUUID();
		String ebayExternalId = "ebay-offer-456";
		PlattformListing ebayListing = PlattformListing.builder()
				.id(UUID.randomUUID()).artikelId(artikelId).plattform(Plattform.EBAY)
				.externalId(ebayExternalId).status(ListingStatus.ACTIVE).build();
		Artikel artikel = Artikel.builder().id(artikelId).status(ArtikelStatus.ACTIVE).build();

		when(listingRepository.findByExternalId(ebayExternalId)).thenReturn(Optional.of(ebayListing));
		when(artikelRepository.findById(artikelId)).thenReturn(Optional.of(artikel));
		when(listingRepository.findByArtikelIdAndStatus(artikelId, ListingStatus.ACTIVE)).thenReturn(List.of());

		syncService.handleEbaySold(ebayExternalId);

		assertThat(artikel.getStatus()).isEqualTo(ArtikelStatus.SOLD);
		verify(delistLogEntryRepository, times(0)).save(any());
		verify(adapterRegistry, times(0)).get(any());
	}
}
