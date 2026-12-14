package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiKey;
import java.util.UUID;
import reactor.core.publisher.Mono;

public interface ApiKeyRepository {

	Mono<ApiKey> save(UUID apiId, String keyPrefix, String keyHash);
}
