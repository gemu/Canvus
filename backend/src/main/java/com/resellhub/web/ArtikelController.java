package com.resellhub.web;

import com.resellhub.domain.ArtikelBild;
import com.resellhub.domain.ArtikelStatus;
import com.resellhub.domain.Plattform;
import com.resellhub.dto.ArtikelResponse;
import com.resellhub.dto.ArtikelUpdateRequest;
import com.resellhub.dto.ArtikelUpdateResponse;
import com.resellhub.dto.DeleteResponse;
import com.resellhub.dto.DescriptionResponse;
import com.resellhub.dto.TitleResponse;
import com.resellhub.repository.ArtikelBildRepository;
import com.resellhub.service.ArtikelService;
import com.resellhub.service.ContentGenerationService;
import com.resellhub.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ArtikelController {

	private final ArtikelService artikelService;
	private final ContentGenerationService contentGenerationService;
	private final ArtikelMapper artikelMapper;
	private final ArtikelBildRepository artikelBildRepository;
	private final StorageService storageService;

	@GetMapping("/api/artikel")
	public List<ArtikelResponse> list(
			@RequestParam(required = false) ArtikelStatus status,
			@RequestParam(required = false) Plattform plattform) {
		return artikelService.findByFilters(status, plattform).stream()
				.map(artikelMapper::toResponse)
				.toList();
	}

	@GetMapping("/api/artikel/{id}")
	public ArtikelResponse get(@PathVariable UUID id) {
		return artikelMapper.toResponse(artikelService.getOrThrow(id));
	}

	@PutMapping("/api/artikel/{id}")
	public ArtikelUpdateResponse update(@PathVariable UUID id, @RequestBody ArtikelUpdateRequest request) {
		var result = artikelService.update(id, request);
		return new ArtikelUpdateResponse(artikelMapper.toResponse(result.artikel()), result.platformFailures());
	}

	@DeleteMapping("/api/artikel/{id}")
	public DeleteResponse delete(@PathVariable UUID id, @RequestParam(defaultValue = "false") boolean confirm) {
		if (!confirm) {
			throw new IllegalArgumentException("Deleting an Artikel requires confirm=true (destructive action)");
		}
		return new DeleteResponse(artikelService.delete(id));
	}

	@PostMapping("/api/artikel/{id}/regenerate-title")
	public TitleResponse regenerateTitle(@PathVariable UUID id) {
		return new TitleResponse(contentGenerationService.regenerateTitle(id));
	}

	@PostMapping("/api/artikel/{id}/regenerate-description")
	public DescriptionResponse regenerateDescription(@PathVariable UUID id) {
		return new DescriptionResponse(contentGenerationService.regenerateDescription(id));
	}

	@GetMapping("/api/artikel/{artikelId}/bilder/{bildId}")
	public ResponseEntity<byte[]> getImage(@PathVariable UUID artikelId, @PathVariable UUID bildId) {
		ArtikelBild bild = artikelBildRepository.findById(bildId)
				.filter(b -> b.getArtikelId().equals(artikelId))
				.orElseThrow(() -> new NoSuchElementException("Image not found: " + bildId));
		byte[] data = storageService.download(bild.getOriginalUrl());
		String contentType = storageService.contentType(bild.getOriginalUrl());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_TYPE, contentType != null ? contentType : MediaType.IMAGE_JPEG_VALUE)
				.body(data);
	}
}
