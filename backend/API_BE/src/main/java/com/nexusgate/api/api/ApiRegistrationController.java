package com.nexusgate.api.api;

import com.nexusgate.application.api.ApiKeyService;
import com.nexusgate.application.api.ApiRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/apis")
public class ApiRegistrationController {

	private final ApiRegistrationService apiRegistrationService;
	private final ApiKeyService apiKeyService;

	public ApiRegistrationController(ApiRegistrationService apiRegistrationService, ApiKeyService apiKeyService) {
		this.apiRegistrationService = apiRegistrationService;
		this.apiKeyService = apiKeyService;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<ApiDefinitionResponse> register(@Valid @RequestBody ApiRegistrationRequest request) {
		return apiRegistrationService
				.register(request.name(), request.slug(), request.description(), request.targetUrl())
				.map(ApiDefinitionResponse::from);
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public Flux<ApiDefinitionResponse> findAll() {
		return apiRegistrationService.findAll().map(ApiDefinitionResponse::from);
	}

	@GetMapping(value = "/{slug}", produces = MediaType.APPLICATION_JSON_VALUE)
	public Mono<ApiDefinitionResponse> findBySlug(@PathVariable String slug) {
		return apiRegistrationService.findBySlug(slug).map(ApiDefinitionResponse::from);
	}

	@PutMapping(value = "/{slug}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Mono<ApiDefinitionResponse> update(
			@PathVariable String slug,
			@Valid @RequestBody ApiUpdateRequest request
	) {
		return apiRegistrationService
				.update(slug, request.name(), request.description(), request.targetUrl(), request.status())
				.map(ApiDefinitionResponse::from);
	}

	@DeleteMapping("/{slug}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> delete(@PathVariable String slug) {
		return apiRegistrationService.delete(slug);
	}

	@PostMapping(value = "/{slug}/keys", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<ApiKeyResponse> generateApiKey(@PathVariable String slug) {
		return apiKeyService.generateForApi(slug).map(ApiKeyResponse::from);
	}

	@GetMapping(value = "/{slug}/keys", produces = MediaType.APPLICATION_JSON_VALUE)
	public Flux<ApiKeySummaryResponse> findApiKeys(@PathVariable String slug) {
		return apiKeyService.findForApi(slug).map(ApiKeySummaryResponse::from);
	}

	@DeleteMapping("/{slug}/keys/{keyId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public Mono<Void> revokeApiKey(@PathVariable String slug, @PathVariable UUID keyId) {
		return apiKeyService.revoke(slug, keyId);
	}

	@PostMapping(value = "/{slug}/keys/{keyId}/rotate", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public Mono<ApiKeyResponse> rotateApiKey(@PathVariable String slug, @PathVariable UUID keyId) {
		return apiKeyService.rotate(slug, keyId).map(ApiKeyResponse::from);
	}
}
