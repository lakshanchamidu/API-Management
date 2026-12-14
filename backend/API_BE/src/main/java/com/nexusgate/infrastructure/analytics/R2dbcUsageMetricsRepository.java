package com.nexusgate.infrastructure.analytics;

import com.nexusgate.application.analytics.UsageMetricsRepository;
import com.nexusgate.domain.analytics.UsageMetric;
import com.nexusgate.domain.audit.AuditLog;
import java.time.ZoneOffset;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class R2dbcUsageMetricsRepository implements UsageMetricsRepository {

	private final DatabaseClient databaseClient;

	public R2dbcUsageMetricsRepository(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<Void> record(AuditLog auditLog) {
		return databaseClient.sql("""
				INSERT INTO api_usage_metrics (
					metric_date, request_path, http_method, response_status,
					request_count, total_duration_ms
				)
				VALUES (:metricDate, :requestPath, :httpMethod, :responseStatus, 1, :durationMs)
				ON CONFLICT (metric_date, request_path, http_method, response_status)
				DO UPDATE SET
					request_count = api_usage_metrics.request_count + 1,
					total_duration_ms = api_usage_metrics.total_duration_ms + EXCLUDED.total_duration_ms
				""")
				.bind("metricDate", auditLog.createdAt().atZone(ZoneOffset.UTC).toLocalDate())
				.bind("requestPath", auditLog.requestPath())
				.bind("httpMethod", auditLog.httpMethod())
				.bind("responseStatus", auditLog.responseStatus())
				.bind("durationMs", auditLog.durationMs())
				.fetch()
				.rowsUpdated()
				.then();
	}

	@Override
	public Flux<UsageMetric> findRecent() {
		return databaseClient.sql("""
				SELECT metric_date, request_path, http_method, response_status,
					request_count, total_duration_ms
				FROM api_usage_metrics
				WHERE metric_date >= CURRENT_DATE - INTERVAL '30 days'
				ORDER BY metric_date DESC, request_count DESC
				""")
				.map((row, metadata) -> new UsageMetric(
						row.get("metric_date", java.time.LocalDate.class),
						row.get("request_path", String.class),
						row.get("http_method", String.class),
						row.get("response_status", Integer.class),
						row.get("request_count", Long.class),
						row.get("total_duration_ms", Long.class)
				))
				.all();
	}
}
