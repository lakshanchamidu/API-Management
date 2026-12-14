package com.nexusgate.gateway.security;

import com.nexusgate.gateway.routes.GatewayRouteResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class ApiKeyAuthenticationFilter implements GlobalFilter, Ordered {

	private final WebClient.Builder webClientBuilder;
	private final String managementBaseUrl;
	private final String gatewayToken;

	public ApiKeyAuthenticationFilter(
			WebClient.Builder webClientBuilder,
			@Value("${nexusgate.management.base-url}") String managementBaseUrl,
			@Value("${nexusgate.gateway.internal-token}") String gatewayToken
	) {
		this.webClientBuilder = webClientBuilder;
		this.managementBaseUrl = managementBaseUrl;
		this.gatewayToken = gatewayToken;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		if (!exchange.getRequest().getPath().value().startsWith("/api/")) {
			return chain.filter(exchange);
		}

		String rawApiKey = exchange.getRequest().getHeaders().getFirst("X-API-Key");
		if (rawApiKey == null || rawApiKey.isBlank()) {
			return reject(exchange);
		}

		return webClientBuilder.build()
				.get()
				.uri(managementBaseUrl + "/internal/gateway/api-keys/validate")
				.header("X-Gateway-Token", gatewayToken)
				.header("X-API-Key", rawApiKey)
				.retrieve()
				.bodyToMono(ApiKeyValidationResponse.class)
				.flatMap(response -> chain.filter(exchange))
				.onErrorResume(error -> reject(exchange));
	}

	private Mono<Void> reject(ServerWebExchange exchange) {
		exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
		exchange.getResponse().getHeaders().setContentLength(0);
		return exchange.getResponse().setComplete();
	}

	@Override
	public int getOrder() {
		return -100;
	}

	private record ApiKeyValidationResponse(String keyId, String apiId, String keyPrefix) {
	}
}
