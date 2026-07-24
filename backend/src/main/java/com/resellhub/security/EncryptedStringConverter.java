package com.resellhub.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Encrypts PlattformCredential values at rest with AES-GCM using resellhub.security.encryption-key.
 * Without a configured key (local dev, no real credentials yet), falls back to plaintext so the
 * app still runs - this is flagged loudly so it's never mistaken for a production setup.
 */
@Slf4j
@Component
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {

	private static final String ALGORITHM = "AES/GCM/NoPadding";
	private static final int GCM_IV_LENGTH_BYTES = 12;
	private static final int GCM_TAG_LENGTH_BITS = 128;

	private final SecretKeySpec keySpec;

	public EncryptedStringConverter(@Value("${resellhub.security.encryption-key:}") String base64Key) {
		if (base64Key == null || base64Key.isBlank()) {
			log.warn("resellhub.security.encryption-key is not set - platform credentials will be stored in PLAINTEXT. "
					+ "Set ENCRYPTION_KEY before storing real credentials.");
			this.keySpec = null;
		} else {
			this.keySpec = new SecretKeySpec(Base64.getDecoder().decode(base64Key), "AES");
		}
	}

	@Override
	public String convertToDatabaseColumn(String attribute) {
		if (attribute == null) {
			return null;
		}
		if (keySpec == null) {
			return attribute;
		}
		try {
			byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
			new SecureRandom().nextBytes(iv);
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
			byte[] cipherText = cipher.doFinal(attribute.getBytes(StandardCharsets.UTF_8));
			byte[] combined = new byte[iv.length + cipherText.length];
			System.arraycopy(iv, 0, combined, 0, iv.length);
			System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);
			return Base64.getEncoder().encodeToString(combined);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to encrypt credential value", e);
		}
	}

	@Override
	public String convertToEntityAttribute(String dbData) {
		if (dbData == null) {
			return null;
		}
		if (keySpec == null) {
			return dbData;
		}
		try {
			byte[] combined = Base64.getDecoder().decode(dbData);
			byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
			System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH_BYTES);
			byte[] cipherText = new byte[combined.length - GCM_IV_LENGTH_BYTES];
			System.arraycopy(combined, GCM_IV_LENGTH_BYTES, cipherText, 0, cipherText.length);
			Cipher cipher = Cipher.getInstance(ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
			return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to decrypt credential value", e);
		}
	}
}
