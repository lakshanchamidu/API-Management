package com.nexusgate.gateway.routes;

import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Component
public class ManagementRouteDefinitionLocator implements RouteDefinitionLocator {

	private final WebClient.Builder webClientBuilder;
	private final String managementBaseUrl;
	private final String internalToken;

	public ManagementRouteDefinitionLocator(
			WebClient.Builder webClientBuilder,
			@Value("${nexusgate.management.base-url}") String managementBaseUrl,
			@Value("${nexusgate.gateway.internal-token}") String internalToken
	) {
		this.webClientBuilder = webClientBuilder;
		this.managementBaseUrl = managementBaseUrl;
		this.internalToken = internalToken;
	}

	@Override
	public Flux<RouteDefinition> getRouteDefinitions() {
		return webClientBuilder.build()
				.get()
				.uri(managementBaseUrl + "/internal/gateway/routes")
				.header("X-Gateway-Token", internalToken)
				.retrieve()
				.bodyToFlux(GatewayRouteResponse.class)
				.map(this::toRouteDefinition)
				.onErrorResume(error -> Flux.empty());
	}

	private RouteDefinition toRouteDefinition(GatewayRouteResponse route) {
		RouteDefinition definition = new RouteDefinition();
		definition.setId(route.id());
		definition.setUri(URI.create(route.targetUri()));
		definition.setPredicates(List.of(new PredicateDefinition("Path=" + route.path())));
		FilterDefinition rateLimiter = new FilterDefinition("RequestRateLimiter");
		rateLimiter.addArg("rate-limiter", "#{@redisRateLimiter}");
		rateLimiter.addArg("key-resolver", "#{@ipAndRouteKeyResolver}");
		definition.setFilters(List.of(rateLimiter));
		return definition;
	}
}
