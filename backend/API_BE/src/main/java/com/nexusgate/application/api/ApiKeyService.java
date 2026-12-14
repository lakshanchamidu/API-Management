package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiKey;
import java.util.Locale;
import java.util.UUID;
import java.util.Locale;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Service
public class ApiKeyService {

	private final ApiDefinitionRepository apiDefinitionRepository;
	private final ApiKeyRepository apiKeyRepository;
	private final ApiKeyGenerator apiKeyGenerator;

	public ApiKeyService(
			ApiDefinitionRepository apiDefinitionRepository,
			ApiKeyRepository apiKeyRepository,
			ApiKeyGenerator apiKeyGenerator
	) {
		this.apiDefinitionRepository = apiDefinitionRepository;
		this.apiKeyRepository = apiKeyRepository;
		this.apiKeyGenerator = apiKeyGenerator;
	}

	public Mono<CreatedApiKey> generateForApi(String slug) {
		return apiDefinitionRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new ApiNotFoundException()))
				.flatMap(api -> saveGeneratedKey(api.id()));
	}

	public Flux<ApiKey> findForApi(String slug) {
		return apiDefinitionRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new ApiNotFoundException()))
				.flatMapMany(api -> apiKeyRepository.findByApiId(api.id()));
	}

	private Mono<CreatedApiKey> saveGeneratedKey(UUID apiId) {
		ApiKeyGenerator.GeneratedApiKey generated = apiKeyGenerator.generate();
		return apiKeyRepository.save(apiId, generated.keyPrefix(), generated.keyHash())
				.map(saved -> new CreatedApiKey(generated.rawKey(), saved));
	}

	public Mono<Void> revoke(String slug, UUID keyId) {
		return apiDefinitionRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new ApiNotFoundException()))
				.flatMap(api -> apiKeyRepository.revoke(api.id(), keyId))
				.flatMap(revoked -> revoked
						? Mono.empty()
						: Mono.error(new ApiKeyNotFoundException()));
	}

	public Mono<CreatedApiKey> rotate(String slug, UUID keyId) {
		return apiDefinitionRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new ApiNotFoundException()))
				.flatMap(api -> apiKeyRepository.revoke(api.id(), keyId)
						.flatMap(revoked -> revoked
								? saveGeneratedKey(api.id())
								: Mono.error(new ApiKeyNotFoundException())));
	}

	public record CreatedApiKey(String rawKey, ApiKey storedKey) {
	}
}
