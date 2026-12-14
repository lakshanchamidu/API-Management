package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiDefinition;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

public interface ApiDefinitionRepository {

	Mono<ApiDefinition> save(String name, String slug, String description, String targetUrl);

	Mono<Boolean> existsBySlug(String slug);

	Flux<ApiDefinition> findAll();

	Mono<ApiDefinition> findBySlug(String slug);

	Mono<ApiDefinition> updateBySlug(String slug, String name, String description, String targetUrl, String status);

	Mono<Boolean> deleteBySlug(String slug);
}
