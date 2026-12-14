package com.nexusgate.application.analytics;

import com.nexusgate.domain.audit.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.util.concurrent.CompletableFuture;

@Component
public class AuditEventConsumer {

	private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

	private final UsageMetricsRepository usageMetricsRepository;
	private final ObjectMapper objectMapper;

	public AuditEventConsumer(UsageMetricsRepository usageMetricsRepository, ObjectMapper objectMapper) {
		this.usageMetricsRepository = usageMetricsRepository;
		this.objectMapper = objectMapper;
	}

	@KafkaListener(
			topics = "${nexusgate.kafka.audit-topic}",
			groupId = "${nexusgate.kafka.analytics-group-id}"
	)
	public CompletableFuture<Void> consume(String payload) {
		try {
			AuditLog auditLog = objectMapper.readValue(payload, AuditLog.class);
			return usageMetricsRepository.record(auditLog).toFuture();
		} catch (JacksonException exception) {
			log.error("Skipping invalid audit event payload", exception);
			return CompletableFuture.completedFuture(null);
		}
	}
}
