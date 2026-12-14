package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiKey;
import java.util.UUID;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

public interface ApiKeyRepository {

	Mono<ApiKey> save(UUID apiId, String keyPrefix, String keyHash);

	Flux<ApiKey> findByApiId(UUID apiId);

	Mono<Boolean> revoke(UUID apiId, UUID keyId);

	Mono<ApiKey> findActiveByHash(String keyHash);
}
