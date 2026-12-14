package com.nexusgate.application.analytics;

import com.nexusgate.domain.analytics.UsageMetric;
import com.nexusgate.domain.audit.AuditLog;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UsageMetricsRepository {

	Mono<Void> record(AuditLog auditLog);

	Flux<UsageMetric> findRecent();
}
