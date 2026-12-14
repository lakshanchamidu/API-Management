package com.nexusgate.infrastructure.audit;

import com.nexusgate.application.audit.AuditLogRepository;
import com.nexusgate.domain.audit.AuditLog;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Repository
public class R2dbcAuditLogRepository implements AuditLogRepository {

	private final DatabaseClient databaseClient;

	public R2dbcAuditLogRepository(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<AuditLog> save(AuditLog auditLog) {
		var query = databaseClient.sql("""
				INSERT INTO audit_logs (
					actor_id, event_type, http_method, request_path,
					response_status, client_ip, duration_ms
				)
				VALUES (:actorId, :eventType, :httpMethod, :requestPath,
					:responseStatus, CAST(:clientIp AS inet), :durationMs)
				RETURNING id, actor_id, event_type, http_method, request_path,
					response_status, client_ip::text, duration_ms, created_at
				""")
				.bind("eventType", auditLog.eventType())
				.bind("httpMethod", auditLog.httpMethod())
				.bind("requestPath", auditLog.requestPath())
				.bind("responseStatus", auditLog.responseStatus())
				.bind("durationMs", auditLog.durationMs());
		query = auditLog.actorId() == null
				? query.bindNull("actorId", java.util.UUID.class)
				: query.bind("actorId", auditLog.actorId());
		query = auditLog.clientIp() == null
				? query.bindNull("clientIp", String.class)
				: query.bind("clientIp", auditLog.clientIp());
		return query.map((row, metadata) -> new AuditLog(
				row.get("id", java.util.UUID.class),
				row.get("actor_id", java.util.UUID.class),
				row.get("event_type", String.class),
				row.get("http_method", String.class),
				row.get("request_path", String.class),
				row.get("response_status", Integer.class),
				row.get("client_ip", String.class),
				row.get("duration_ms", Long.class),
				row.get("created_at", java.time.Instant.class)
		)).one();
	}

	@Override
	public Flux<AuditLog> findRecent() {
		return databaseClient.sql("""
				SELECT id, actor_id, event_type, http_method, request_path,
					response_status, client_ip::text, duration_ms, created_at
				FROM audit_logs
				ORDER BY created_at DESC
				LIMIT 100
				""")
				.map((row, metadata) -> new AuditLog(
						row.get("id", java.util.UUID.class),
						row.get("actor_id", java.util.UUID.class),
						row.get("event_type", String.class),
						row.get("http_method", String.class),
						row.get("request_path", String.class),
						row.get("response_status", Integer.class),
						row.get("client_ip", String.class),
						row.get("duration_ms", Long.class),
						row.get("created_at", java.time.Instant.class)
				))
				.all();
	}
}
