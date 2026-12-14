package com.nexusgate.api.gateway;

import com.nexusgate.application.api.ApiKeyValidationService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/internal/gateway/api-keys")
public class GatewayApiKeyController {

	private final ApiKeyValidationService apiKeyValidationService;
	private final byte[] gatewayToken;

	public GatewayApiKeyController(
			ApiKeyValidationService apiKeyValidationService,
			@Value("${gateway.internal-token}") String gatewayToken
	) {
		this.apiKeyValidationService = apiKeyValidationService;
		this.gatewayToken = gatewayToken.getBytes(StandardCharsets.UTF_8);
	}

	@GetMapping("/validate")
	public Mono<ApiKeyValidationResponse> validate(
			@RequestHeader(value = "X-Gateway-Token", required = false) String providedGatewayToken,
			@RequestHeader(value = "X-API-Key", required = false) String rawApiKey
	) {
		if (!isAuthorized(providedGatewayToken)) {
			return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid gateway credentials"));
		}
		return apiKeyValidationService.validate(rawApiKey)
				.map(key -> new ApiKeyValidationResponse(key.id(), key.apiId(), key.keyPrefix()))
				.switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API key")));
	}

	private boolean isAuthorized(String providedToken) {
		return providedToken != null && MessageDigest.isEqual(
				gatewayToken, providedToken.getBytes(StandardCharsets.UTF_8)
		);
	}
}
