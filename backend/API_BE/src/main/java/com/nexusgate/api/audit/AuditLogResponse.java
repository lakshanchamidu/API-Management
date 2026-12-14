package com.nexusgate.api.audit;

import com.nexusgate.domain.audit.AuditLog;
import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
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

	public static AuditLogResponse from(AuditLog log) {
		return new AuditLogResponse(log.id(), log.actorId(), log.eventType(), log.httpMethod(), log.requestPath(), log.responseStatus(), log.clientIp(), log.durationMs(), log.createdAt());
	}
}
