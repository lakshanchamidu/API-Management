package com.nexusgate.configuration;

import com.nexusgate.application.audit.AuditLogRepository;
import com.nexusgate.application.audit.AuditEventPublisher;
import com.nexusgate.domain.audit.AuditLog;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class AuditLoggingWebFilter implements WebFilter {

	private final AuditLogRepository auditLogRepository;
	private final AuditEventPublisher auditEventPublisher;
	private final Clock clock;

	public AuditLoggingWebFilter(
			AuditLogRepository auditLogRepository,
			AuditEventPublisher auditEventPublisher,
			Clock clock
	) {
		this.auditLogRepository = auditLogRepository;
		this.auditEventPublisher = auditEventPublisher;
		this.clock = clock;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		Instant startedAt = clock.instant();
		return chain.filter(exchange)
				.then(Mono.defer(() -> exchange.getPrincipal()
						.cast(Authentication.class)
						.map(Authentication::getName)
						.defaultIfEmpty("anonymous")
						.flatMap(actor -> saveAuditLog(exchange, startedAt, actor)
								.doOnNext(auditEventPublisher::publish))
						.onErrorResume(error -> Mono.empty())
						.then()));
	}

	private Mono<AuditLog> saveAuditLog(ServerWebExchange exchange, Instant startedAt, String actor) {
		ServerHttpRequest request = exchange.getRequest();
		int responseStatus = exchange.getResponse().getStatusCode() == null
				? HttpStatus.INTERNAL_SERVER_ERROR.value()
				: exchange.getResponse().getStatusCode().value();
		return auditLogRepository.save(new AuditLog(
				null,
				parseActorId(actor),
				eventType(request.getMethod().name()),
				request.getMethod().name(),
				request.getPath().value(),
				responseStatus,
				request.getRemoteAddress() == null ? null : request.getRemoteAddress().getAddress().getHostAddress(),
				Math.max(0, Duration.between(startedAt, clock.instant()).toMillis()),
				clock.instant()
		));
	}

	private UUID parseActorId(String actor) {
		try {
			return UUID.fromString(actor);
		} catch (IllegalArgumentException exception) {
			return null;
		}
	}

	private String eventType(String method) {
		return switch (method) {
			case "POST" -> "CREATE";
			case "PUT", "PATCH" -> "UPDATE";
			case "DELETE" -> "DELETE";
			default -> "READ";
		};
	}

}
