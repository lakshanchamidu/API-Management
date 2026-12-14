package com.nexusgate.application.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.api.ApiKey;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

class ApiKeyValidationServiceTest {

	private final ApiKeyRepository repository = mock(ApiKeyRepository.class);
	private final ApiKeyGenerator generator = mock(ApiKeyGenerator.class);
	private final ApiKeyValidationService service = new ApiKeyValidationService(repository, generator);

	@Test
	void returnsAnActiveKeyForItsRawValue() {
		ApiKey key = new ApiKey(
				UUID.randomUUID(), UUID.randomUUID(), "ng_abc12345", Instant.parse("2026-01-01T00:00:00Z"), null, null
		);
		when(generator.hash("ng_raw-key")).thenReturn("hashed-key");
		when(repository.findActiveByHash("hashed-key")).thenReturn(Mono.just(key));

		ApiKey result = service.validate("ng_raw-key").block();

		assertThat(result).isEqualTo(key);
	}

	@Test
	void returnsEmptyForBlankKeys() {
		assertThat(service.validate(" ").block()).isNull();
	}
}
