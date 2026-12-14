package com.nexusgate.domain.audit;

import java.time.Instant;
import java.util.UUID;

public record AuditLog(
		UUID id,
		UUID actorId,
		String eventType,
		String httpMethod,
		String requestPath,
		int responseStatus,
		String clientIp,
		long durationMs,
		Instant createdAt
) {
}
