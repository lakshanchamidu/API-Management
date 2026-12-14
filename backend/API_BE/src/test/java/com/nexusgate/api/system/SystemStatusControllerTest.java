package com.nexusgate.api.system;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.api.system.dto.SystemStatusResponse;
import com.nexusgate.application.system.SystemStatusService;
import java.time.Instant;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;

class SystemStatusControllerTest {

	private final SystemStatusService systemStatusService = mock(SystemStatusService.class);
	private final WebTestClient webTestClient = WebTestClient
			.bindToController(new SystemStatusController(systemStatusService))
			.build();

	@Test
	void returnsSystemStatus() {
		when(systemStatusService.getStatus()).thenReturn(new SystemStatusResponse(
				"UP",
				"nexusgate-management",
				Instant.parse("2026-01-01T00:00:00Z")
		));

		webTestClient.get()
				.uri("/api/v1/system/status")
				.exchange()
				.expectStatus().isOk()
				.expectHeader().contentType(MediaType.APPLICATION_JSON)
				.expectBody()
				.jsonPath("$.status").isEqualTo("UP")
				.jsonPath("$.service").isEqualTo("nexusgate-management")
				.jsonPath("$.timestamp").isEqualTo("2026-01-01T00:00:00Z");
	}
}
