package com.nexusgate.application.api;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyGenerator {

	private static final String PREFIX = "ng_";
	private final SecureRandom secureRandom = new SecureRandom();

	public GeneratedApiKey generate() {
		byte[] randomBytes = new byte[32];
		secureRandom.nextBytes(randomBytes);
		String rawKey = PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
		String keyPrefix = rawKey.substring(0, 12);
		return new GeneratedApiKey(rawKey, keyPrefix, sha256(rawKey));
	}

	private String sha256(String value) {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(value.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(digest.length * 2);
			for (byte current : digest) {
				hex.append(String.format("%02x", current));
			}
			return hex.toString();
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is not available", exception);
		}
	}

	public record GeneratedApiKey(String rawKey, String keyPrefix, String keyHash) {
	}
}
