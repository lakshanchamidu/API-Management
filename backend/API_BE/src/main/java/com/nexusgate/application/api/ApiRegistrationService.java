package com.nexusgate.application.api;

import com.nexusgate.domain.api.ApiDefinition;
import java.util.Locale;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Service
public class ApiRegistrationService {

	private final ApiDefinitionRepository apiDefinitionRepository;
	private final TargetUrlValidator targetUrlValidator;

	public ApiRegistrationService(
			ApiDefinitionRepository apiDefinitionRepository,
			TargetUrlValidator targetUrlValidator
	) {
		this.apiDefinitionRepository = apiDefinitionRepository;
		this.targetUrlValidator = targetUrlValidator;
	}

	public Mono<ApiDefinition> register(String name, String slug, String description, String targetUrl) {
		String normalizedSlug = slug.trim().toLowerCase(Locale.ROOT);
		targetUrlValidator.validate(targetUrl);
		return apiDefinitionRepository.existsBySlug(normalizedSlug)
				.flatMap(exists -> exists
						? Mono.error(new ApiAlreadyExistsException())
						: apiDefinitionRepository.save(
								name.trim(), normalizedSlug, description == null ? null : description.trim(), targetUrl.trim()
						));
	}

	public Flux<ApiDefinition> findAll() {
		return apiDefinitionRepository.findAll();
	}

	public Mono<ApiDefinition> findBySlug(String slug) {
		return apiDefinitionRepository.findBySlug(slug.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new ApiNotFoundException()));
	}

	public Mono<ApiDefinition> update(
			String slug,
			String name,
			String description,
			String targetUrl,
			String status
	) {
		String normalizedSlug = slug.trim().toLowerCase(Locale.ROOT);
		targetUrlValidator.validate(targetUrl);
		return apiDefinitionRepository.updateBySlug(
				normalizedSlug,
				name.trim(),
				description == null ? null : description.trim(),
				targetUrl.trim(),
				status
		).switchIfEmpty(Mono.error(new ApiNotFoundException()));
	}

	public Mono<Void> delete(String slug) {
		String normalizedSlug = slug.trim().toLowerCase(Locale.ROOT);
		return apiDefinitionRepository.deleteBySlug(normalizedSlug)
				.flatMap(deleted -> deleted
						? Mono.empty()
						: Mono.error(new ApiNotFoundException()));
	}
}
