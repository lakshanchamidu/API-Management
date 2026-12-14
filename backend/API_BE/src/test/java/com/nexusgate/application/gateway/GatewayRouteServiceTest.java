package com.nexusgate.application.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.application.api.ApiRegistrationService;
import com.nexusgate.domain.api.ApiDefinition;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;

class GatewayRouteServiceTest {

	private final ApiRegistrationService apiRegistrationService = mock(ApiRegistrationService.class);
	private final GatewayRouteService service = new GatewayRouteService(
			apiRegistrationService, "test-gateway-token"
	);

	@Test
	void returnsOnlyActiveApiRoutes() {
		ApiDefinition activeApi = api("orders", "ACTIVE", "https://orders.example.com");
		ApiDefinition inactiveApi = api("legacy", "INACTIVE", "https://legacy.example.com");
		when(apiRegistrationService.findAll()).thenReturn(Flux.just(activeApi, inactiveApi));

		var routes = service.findActiveRoutes().collectList().block();

		assertThat(routes).hasSize(1);
		assertThat(routes.getFirst().id()).isEqualTo("orders");
		assertThat(routes.getFirst().path()).isEqualTo("/api/orders/**");
		assertThat(routes.getFirst().targetUri()).isEqualTo("https://orders.example.com");
	}

	@Test
	void comparesGatewayTokenSafely() {
		assertThat(service.isAuthorized("test-gateway-token")).isTrue();
		assertThat(service.isAuthorized("wrong-token")).isFalse();
		assertThat(service.isAuthorized(null)).isFalse();
	}

	private ApiDefinition api(String slug, String status, String targetUrl) {
		Instant now = Instant.parse("2026-01-01T00:00:00Z");
		return new ApiDefinition(UUID.randomUUID(), slug, slug, null, targetUrl, status, now, now);
	}
}
