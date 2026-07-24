package com.resellhub.web;

import com.resellhub.domain.Artikel;
import com.resellhub.dto.UploadResponse;
import com.resellhub.service.ImageIngestService;
import com.resellhub.service.UploadedImage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ImageUploadController {

	private final ImageIngestService imageIngestService;

	@PostMapping("/api/artikel/upload")
	@ResponseStatus(HttpStatus.CREATED)
	public UploadResponse upload(@RequestParam("images") List<MultipartFile> images) {
		List<UploadedImage> uploaded = images.stream()
				.map(this::toUploadedImage)
				.toList();
		Artikel artikel = imageIngestService.ingest(uploaded);
		return new UploadResponse(artikel.getId());
	}

	private UploadedImage toUploadedImage(MultipartFile file) {
		try {
			String contentType = file.getContentType() != null ? file.getContentType() : "image/jpeg";
			return new UploadedImage(file.getBytes(), contentType);
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to read uploaded image " + file.getOriginalFilename(), e);
		}
	}
}
