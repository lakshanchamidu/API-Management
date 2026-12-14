package com.nexusgate.application.gateway;

import com.nexusgate.api.gateway.GatewayRouteResponse;
import com.nexusgate.application.api.ApiRegistrationService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class GatewayRouteService {

	private final ApiRegistrationService apiRegistrationService;
	private final byte[] gatewayToken;

	public GatewayRouteService(
			ApiRegistrationService apiRegistrationService,
			@Value("${gateway.internal-token}") String gatewayToken
	) {
		this.apiRegistrationService = apiRegistrationService;
		this.gatewayToken = gatewayToken.getBytes(StandardCharsets.UTF_8);
	}

	public boolean isAuthorized(String providedToken) {
		return providedToken != null && MessageDigest.isEqual(
				gatewayToken,
				providedToken.getBytes(StandardCharsets.UTF_8)
		);
	}

	public Flux<GatewayRouteResponse> findActiveRoutes() {
		return apiRegistrationService.findAll()
				.filter(api -> "ACTIVE".equals(api.status()))
				.map(api -> new GatewayRouteResponse(
						api.slug(), "/api/" + api.slug() + "/**", api.targetUrl()
				));
	}
}
