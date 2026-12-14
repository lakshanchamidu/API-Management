package com.nexusgate.domain.api;

import java.time.Instant;
import java.util.UUID;

public record ApiDefinition(
		UUID id,
		String name,
		String slug,
		String description,
		String targetUrl,
		String status,
		Instant createdAt,
		Instant updatedAt
) {
}
