package com.nexusgate.infrastructure.audit;

import com.nexusgate.application.audit.AuditEventPublisher;
import com.nexusgate.domain.audit.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class KafkaAuditEventPublisher implements AuditEventPublisher {

	private static final Logger log = LoggerFactory.getLogger(KafkaAuditEventPublisher.class);

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final String topic;
	private final ObjectMapper objectMapper;

	public KafkaAuditEventPublisher(
			KafkaTemplate<String, String> kafkaTemplate,
			@Value("${nexusgate.kafka.audit-topic}") String topic,
			ObjectMapper objectMapper
	) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
		this.objectMapper = objectMapper;
	}

	@Override
	public void publish(AuditLog auditLog) {
		String key = auditLog.id() == null ? auditLog.requestPath() : auditLog.id().toString();
		String payload;
		try {
			payload = objectMapper.writeValueAsString(auditLog);
		} catch (JacksonException exception) {
			log.warn("Could not serialize audit event for Kafka topic {}", topic, exception);
			return;
		}
		kafkaTemplate.send(topic, key, payload).whenComplete((result, error) -> {
			if (error != null) {
				log.warn("Could not publish audit event to Kafka topic {}", topic, error);
			}
		});
	}
}
