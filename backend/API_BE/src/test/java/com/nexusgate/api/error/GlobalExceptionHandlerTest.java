package com.nexusgate.api.error;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;

class GlobalExceptionHandlerTest {

	private final Clock fixedClock = Clock.fixed(
			Instant.parse("2026-01-01T00:00:00Z"),
			ZoneOffset.UTC
	);
	private final GlobalExceptionHandler handler = new GlobalExceptionHandler(fixedClock);

	@Test
	void hidesUnexpectedExceptionDetails() {
		ServerWebExchange exchange = MockServerWebExchange.from(
				MockServerHttpRequest.get("/api/v1/system/status").build()
		);

		ResponseEntity<ApiErrorResponse> response = handler.handleUnexpectedError(
				new IllegalStateException("database password leaked"),
				exchange
		);

		assertThat(response.getStatusCode().value()).isEqualTo(500);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().code()).isEqualTo("INTERNAL_SERVER_ERROR");
		assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
		assertThat(response.getBody().message()).doesNotContain("database password");
		assertThat(response.getBody().path()).isEqualTo("/api/v1/system/status");
	}
}
