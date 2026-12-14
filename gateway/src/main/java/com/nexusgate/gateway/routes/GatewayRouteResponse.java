package com.nexusgate.gateway.routes;

public record GatewayRouteResponse(
		String id,
		String path,
		String targetUri
) {
}
