package com.nexusgate.application.system;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SystemStatusServiceTest {

	@Test
	void returnsAnUpStatusUsingTheConfiguredServiceNameAndClock() {
		Clock fixedClock = Clock.fixed(
				Instant.parse("2026-01-01T00:00:00Z"),
				ZoneOffset.UTC
		);
		SystemStatusService service = new SystemStatusService(fixedClock, "nexusgate-management");

		var response = service.getStatus();

		assertThat(response.status()).isEqualTo("UP");
		assertThat(response.service()).isEqualTo("nexusgate-management");
		assertThat(response.timestamp()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
	}
}
