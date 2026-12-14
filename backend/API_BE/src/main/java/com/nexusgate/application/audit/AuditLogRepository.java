package com.nexusgate.application.audit;

import com.nexusgate.domain.audit.AuditLog;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

public interface AuditLogRepository {

	Mono<AuditLog> save(AuditLog auditLog);

	Flux<AuditLog> findRecent();
}
