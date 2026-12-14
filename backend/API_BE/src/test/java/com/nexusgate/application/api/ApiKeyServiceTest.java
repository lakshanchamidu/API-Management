package com.nexusgate.application.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.api.ApiDefinition;
import com.nexusgate.domain.api.ApiKey;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

class ApiKeyServiceTest {

	private final ApiDefinitionRepository apiRepository = mock(ApiDefinitionRepository.class);
	private final ApiKeyRepository keyRepository = mock(ApiKeyRepository.class);
	private final ApiKeyGenerator generator = mock(ApiKeyGenerator.class);
	private final ApiKeyService service = new ApiKeyService(apiRepository, keyRepository, generator);

	@Test
	void storesOnlyTheGeneratedHashAndReturnsTheRawKey() {
		UUID apiId = UUID.randomUUID();
		UUID keyId = UUID.randomUUID();
		ApiDefinition api = new ApiDefinition(
				apiId, "Orders API", "orders-api", null, "https://api.example.com", "ACTIVE",
				Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		ApiKeyGenerator.GeneratedApiKey generated = new ApiKeyGenerator.GeneratedApiKey(
				"ng_raw-secret", "ng_raw-secre", "hashed-secret"
		);
		ApiKey stored = new ApiKey(
				keyId, apiId, "ng_raw-secre", Instant.parse("2026-01-01T00:00:00Z"), null, null
		);
		when(apiRepository.findBySlug("orders-api")).thenReturn(Mono.just(api));
		when(generator.generate()).thenReturn(generated);
		when(keyRepository.save(apiId, "ng_raw-secre", "hashed-secret")).thenReturn(Mono.just(stored));

		ApiKeyService.CreatedApiKey result = service.generateForApi(" ORDERS-API ").block();

		assertThat(result.rawKey()).isEqualTo("ng_raw-secret");
		assertThat(result.storedKey()).isEqualTo(stored);
		verify(keyRepository).save(apiId, "ng_raw-secre", "hashed-secret");
	}

	@Test
	void revokesAnExistingKey() {
		UUID apiId = UUID.randomUUID();
		UUID keyId = UUID.randomUUID();
		ApiDefinition api = new ApiDefinition(
				apiId, "Orders API", "orders-api", null, "https://api.example.com", "ACTIVE",
				Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		when(apiRepository.findBySlug("orders-api")).thenReturn(Mono.just(api));
		when(keyRepository.revoke(apiId, keyId)).thenReturn(Mono.just(true));

		service.revoke("orders-api", keyId).block();

		verify(keyRepository).revoke(apiId, keyId);
	}

	@Test
	void rotatesAnExistingKeyByRevokingTheOldOneAndSavingANewHash() {
		UUID apiId = UUID.randomUUID();
		UUID oldKeyId = UUID.randomUUID();
		UUID newKeyId = UUID.randomUUID();
		ApiDefinition api = new ApiDefinition(
				apiId, "Orders API", "orders-api", null, "https://api.example.com", "ACTIVE",
				Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z")
		);
		ApiKeyGenerator.GeneratedApiKey generated = new ApiKeyGenerator.GeneratedApiKey(
				"ng_new-secret", "ng_new-secr", "new-hash"
		);
		ApiKey stored = new ApiKey(
				newKeyId, apiId, "ng_new-secr", Instant.parse("2026-01-02T00:00:00Z"), null, null
		);
		when(apiRepository.findBySlug("orders-api")).thenReturn(Mono.just(api));
		when(keyRepository.revoke(apiId, oldKeyId)).thenReturn(Mono.just(true));
		when(generator.generate()).thenReturn(generated);
		when(keyRepository.save(apiId, "ng_new-secr", "new-hash")).thenReturn(Mono.just(stored));

		ApiKeyService.CreatedApiKey result = service.rotate("orders-api", oldKeyId).block();

		assertThat(result.rawKey()).isEqualTo("ng_new-secret");
		verify(keyRepository).revoke(apiId, oldKeyId);
		verify(keyRepository).save(apiId, "ng_new-secr", "new-hash");
	}
}
