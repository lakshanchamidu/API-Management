package com.nexusgate.api.api;

import com.nexusgate.application.api.ApiKeyService;
import java.time.Instant;
import java.util.UUID;

public record ApiKeyResponse(
		UUID id,
		UUID apiId,
		String apiKey,
		String keyPrefix,
		Instant createdAt
) {

	public static ApiKeyResponse from(ApiKeyService.CreatedApiKey created) {
		return new ApiKeyResponse(
				created.storedKey().id(),
				created.storedKey().apiId(),
				created.rawKey(),
				created.storedKey().keyPrefix(),
				created.storedKey().createdAt()
		);
	}
}
