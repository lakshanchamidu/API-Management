package com.nexusgate.api.gateway;

import com.nexusgate.application.gateway.GatewayRouteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/internal/gateway/routes")
public class GatewayRouteController {

	private final GatewayRouteService gatewayRouteService;

	public GatewayRouteController(GatewayRouteService gatewayRouteService) {
		this.gatewayRouteService = gatewayRouteService;
	}

	@GetMapping
	public Flux<GatewayRouteResponse> findActiveRoutes(
			@RequestHeader(value = "X-Gateway-Token", required = false) String gatewayToken
	) {
		if (!gatewayRouteService.isAuthorized(gatewayToken)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid gateway credentials");
		}
		return gatewayRouteService.findActiveRoutes();
	}
}
