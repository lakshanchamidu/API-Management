package com.nexusgate.infrastructure.audit;

import com.nexusgate.application.audit.AuditEventPublisher;
import com.nexusgate.domain.audit.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaAuditEventPublisher implements AuditEventPublisher {

	private static final Logger log = LoggerFactory.getLogger(KafkaAuditEventPublisher.class);

	private final KafkaTemplate<String, AuditLog> kafkaTemplate;
	private final String topic;

	public KafkaAuditEventPublisher(
			KafkaTemplate<String, AuditLog> kafkaTemplate,
			@Value("${nexusgate.kafka.audit-topic}") String topic
	) {
		this.kafkaTemplate = kafkaTemplate;
		this.topic = topic;
	}

	@Override
	public void publish(AuditLog auditLog) {
		String key = auditLog.id() == null ? auditLog.requestPath() : auditLog.id().toString();
		kafkaTemplate.send(topic, key, auditLog).whenComplete((result, error) -> {
			if (error != null) {
				log.warn("Could not publish audit event to Kafka topic {}", topic, error);
			}
		});
	}
}
