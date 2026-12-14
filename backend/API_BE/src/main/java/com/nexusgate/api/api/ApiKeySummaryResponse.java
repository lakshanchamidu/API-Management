package com.nexusgate.api.api;

import com.nexusgate.domain.api.ApiKey;
import java.time.Instant;
import java.util.UUID;

public record ApiKeySummaryResponse(
		UUID id,
		UUID apiId,
		String keyPrefix,
		Instant createdAt,
		Instant expiresAt,
		Instant revokedAt
) {

	public static ApiKeySummaryResponse from(ApiKey key) {
		return new ApiKeySummaryResponse(key.id(), key.apiId(), key.keyPrefix(), key.createdAt(), key.expiresAt(), key.revokedAt());
	}
}
