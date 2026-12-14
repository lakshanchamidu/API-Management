package com.nexusgate.application.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApiKeyGeneratorTest {

	private final ApiKeyGenerator generator = new ApiKeyGenerator();

	@Test
	void generatesUniqueKeysAndAHashThatDoesNotEqualTheRawKey() {
		ApiKeyGenerator.GeneratedApiKey first = generator.generate();
		ApiKeyGenerator.GeneratedApiKey second = generator.generate();

		assertThat(first.rawKey()).startsWith("ng_");
		assertThat(first.rawKey()).isNotEqualTo(second.rawKey());
		assertThat(first.keyHash()).hasSize(64);
		assertThat(first.keyHash()).isNotEqualTo(first.rawKey());
		assertThat(first.keyPrefix()).isEqualTo(first.rawKey().substring(0, 12));
	}
}
