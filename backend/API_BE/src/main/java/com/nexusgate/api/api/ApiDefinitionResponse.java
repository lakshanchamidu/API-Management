package com.nexusgate.api.api;

import com.nexusgate.domain.api.ApiDefinition;
import java.time.Instant;
import java.util.UUID;

public record ApiDefinitionResponse(
		UUID id,
		String name,
		String slug,
		String description,
		String targetUrl,
		String status,
		Instant createdAt,
		Instant updatedAt
) {

	public static ApiDefinitionResponse from(ApiDefinition api) {
		return new ApiDefinitionResponse(
				api.id(), api.name(), api.slug(), api.description(), api.targetUrl(),
				api.status(), api.createdAt(), api.updatedAt()
		);
	}
}
