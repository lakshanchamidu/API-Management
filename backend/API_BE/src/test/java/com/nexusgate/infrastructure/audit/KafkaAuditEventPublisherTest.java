package com.nexusgate.infrastructure.audit;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.audit.AuditLog;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.ObjectMapper;

class KafkaAuditEventPublisherTest {

	@SuppressWarnings("unchecked")
	@Test
	void publishesAuditEventUsingItsDatabaseIdAsKafkaKey() {
		KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
		AuditLog auditLog = new AuditLog(
				UUID.randomUUID(), null, "READ", "GET", "/api/v1/system/status",
				200, "127.0.0.1", 5, Instant.parse("2026-01-01T00:00:00Z")
		);
		when(kafkaTemplate.send(eq("test.audit"), eq(auditLog.id().toString()), org.mockito.ArgumentMatchers.anyString()))
				.thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

		new KafkaAuditEventPublisher(kafkaTemplate, "test.audit", new ObjectMapper()).publish(auditLog);

		verify(kafkaTemplate).send(
				eq("test.audit"), eq(auditLog.id().toString()),
				org.mockito.ArgumentMatchers.argThat(payload -> payload.contains("/api/v1/system/status"))
		);
	}
}
