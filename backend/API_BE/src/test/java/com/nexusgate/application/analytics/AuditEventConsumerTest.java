package com.nexusgate.application.analytics;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.audit.AuditLog;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

class AuditEventConsumerTest {

	private final UsageMetricsRepository repository = mock(UsageMetricsRepository.class);
	private final AuditEventConsumer consumer = new AuditEventConsumer(repository, JsonMapper.builder().build());

	@Test
	void convertsAuditEventAndRecordsUsageMetric() throws Exception {
		when(repository.record(any(AuditLog.class))).thenReturn(Mono.empty());
		String payload = """
				{"id":"11111111-1111-1111-1111-111111111111","actorId":null,
				"eventType":"READ","httpMethod":"GET","requestPath":"/api/v1/system/status",
				"responseStatus":200,"clientIp":"127.0.0.1","durationMs":4,
				"createdAt":"2026-01-01T00:00:00Z"}
				""";

		CompletableFuture<Void> result = consumer.consume(payload);
		result.get();

		verify(repository).record(any(AuditLog.class));
	}
}
