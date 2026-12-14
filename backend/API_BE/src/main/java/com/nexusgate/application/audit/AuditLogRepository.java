package com.nexusgate.application.audit;

import com.nexusgate.domain.audit.AuditLog;
import reactor.core.publisher.Mono;

public interface AuditLogRepository {

	Mono<AuditLog> save(AuditLog auditLog);
}
