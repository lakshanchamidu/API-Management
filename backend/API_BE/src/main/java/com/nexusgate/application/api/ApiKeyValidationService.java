package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiKey;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ApiKeyValidationService {

	private final ApiKeyRepository apiKeyRepository;
	private final ApiKeyGenerator apiKeyGenerator;

	public ApiKeyValidationService(ApiKeyRepository apiKeyRepository, ApiKeyGenerator apiKeyGenerator) {
		this.apiKeyRepository = apiKeyRepository;
		this.apiKeyGenerator = apiKeyGenerator;
	}

	public Mono<ApiKey> validate(String rawApiKey) {
		if (rawApiKey == null || rawApiKey.isBlank()) {
			return Mono.empty();
		}
		return apiKeyRepository.findActiveByHash(apiKeyGenerator.hash(rawApiKey));
	}
}
