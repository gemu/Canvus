package com.resellhub.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import jakarta.annotation.PostConstruct;
import java.util.UUID;

/**
 * Images are never served directly from S3/MinIO - the dashboard fetches them through a backend
 * proxy endpoint that streams bytes via this service, keeping object storage access encapsulated
 * behind the backend (spec/CLAUDE.md: no business code talks to a platform/storage API directly).
 */
@Slf4j
@Service
public class StorageService {

	private final S3Client s3Client;
	private final String bucket;

	public StorageService(S3Client s3Client, @Value("${resellhub.s3.bucket}") String bucket) {
		this.s3Client = s3Client;
		this.bucket = bucket;
	}

	@PostConstruct
	void ensureBucketExists() {
		try {
			s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
		} catch (S3Exception e) {
			log.info("Bucket {} not found, creating it", bucket);
			s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
		}
	}

	public String upload(byte[] data, String contentType) {
		String key = UUID.randomUUID() + extensionFor(contentType);
		s3Client.putObject(PutObjectRequest.builder()
				.bucket(bucket)
				.key(key)
				.contentType(contentType)
				.build(), RequestBody.fromBytes(data));
		return key;
	}

	public byte[] download(String key) {
		ResponseBytes<GetObjectResponse> object = s3Client.getObject(
				GetObjectRequest.builder().bucket(bucket).key(key).build(),
				ResponseTransformer.toBytes());
		return object.asByteArray();
	}

	public String contentType(String key) {
		return s3Client.headObject(HeadObjectRequest.builder().bucket(bucket).key(key).build()).contentType();
	}

	private static String extensionFor(String contentType) {
		if (contentType == null) {
			return "";
		}
		return switch (contentType) {
			case "image/png" -> ".png";
			case "image/webp" -> ".webp";
			default -> ".jpg";
		};
	}
}
