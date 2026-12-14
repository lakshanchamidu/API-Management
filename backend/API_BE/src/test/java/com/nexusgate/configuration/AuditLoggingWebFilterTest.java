package com.nexusgate.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexusgate.application.audit.AuditLogRepository;
import com.nexusgate.application.audit.AuditEventPublisher;
import com.nexusgate.domain.audit.AuditLog;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class AuditLoggingWebFilterTest {

	private final AuditLogRepository repository = mock(AuditLogRepository.class);
	private final AuditEventPublisher eventPublisher = mock(AuditEventPublisher.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
	private final AuditLoggingWebFilter filter = new AuditLoggingWebFilter(repository, eventPublisher, clock);

	@Test
	void recordsRequestMetadataWithoutSensitivePayloads() {
		when(repository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
		var exchange = MockServerWebExchange.from(
				MockServerHttpRequest.post("/api/v1/apis").build()
		);

		filter.filter(exchange, current -> {
			exchange.getResponse().setStatusCode(HttpStatus.CREATED);
			return Mono.empty();
		}).block();

		ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
		verify(repository).save(captor.capture());
		AuditLog auditLog = captor.getValue();

		assertThat(auditLog.id()).isNull();
		assertThat(auditLog.actorId()).isNull();
		assertThat(auditLog.eventType()).isEqualTo("CREATE");
		assertThat(auditLog.httpMethod()).isEqualTo("POST");
		assertThat(auditLog.requestPath()).isEqualTo("/api/v1/apis");
		assertThat(auditLog.responseStatus()).isEqualTo(201);
		assertThat(auditLog.createdAt()).isEqualTo(clock.instant());
		org.mockito.Mockito.verify(eventPublisher).publish(auditLog);
	}
}
