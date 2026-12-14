package com.nexusgate.api.gateway;

public record GatewayRouteResponse(
		String id,
		String path,
		String targetUri
) {
}
