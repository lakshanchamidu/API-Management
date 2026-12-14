package com.nexusgate.application.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.api.ApiDefinition;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

class ApiRegistrationServiceTest {

	private final ApiDefinitionRepository repository = mock(ApiDefinitionRepository.class);
	private final TargetUrlValidator validator = new TargetUrlValidator();
	private final ApiRegistrationService service = new ApiRegistrationService(repository, validator);

	@Test
	void normalizesSlugBeforeSaving() {
		ApiDefinition api = new ApiDefinition(
				UUID.randomUUID(), "Orders API", "orders-api", null, "https://api.example.com",
				"ACTIVE", Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		when(repository.existsBySlug("orders-api")).thenReturn(Mono.just(false));
		when(repository.save("Orders API", "orders-api", null, "https://api.example.com"))
				.thenReturn(Mono.just(api));

		ApiDefinition result = service.register(" Orders API ", " ORDERS-API ", null, "https://api.example.com").block();

		assertThat(result.slug()).isEqualTo("orders-api");
	}

	@Test
	void returnsAllRegisteredApis() {
		ApiDefinition api = new ApiDefinition(
				UUID.randomUUID(), "Orders API", "orders-api", null, "https://api.example.com",
				"ACTIVE", Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		when(repository.findAll()).thenReturn(Flux.just(api));

		var result = service.findAll().collectList().block();

		assertThat(result).containsExactly(api);
	}

	@Test
	void findsAnApiByNormalizedSlug() {
		ApiDefinition api = new ApiDefinition(
				UUID.randomUUID(), "Orders API", "orders-api", null, "https://api.example.com",
				"ACTIVE", Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		when(repository.findBySlug("orders-api")).thenReturn(Mono.just(api));

		ApiDefinition result = service.findBySlug(" ORDERS-API ").block();

		assertThat(result).isEqualTo(api);
	}
}
