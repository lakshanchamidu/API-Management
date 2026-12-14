package com.nexusgate.domain.api;

import java.time.Instant;
import java.util.UUID;

public record ApiKey(
		UUID id,
		UUID apiId,
		String keyPrefix,
		Instant createdAt,
		Instant expiresAt,
		Instant revokedAt
) {
}
