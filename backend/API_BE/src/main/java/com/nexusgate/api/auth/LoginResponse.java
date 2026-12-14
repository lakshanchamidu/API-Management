package com.nexusgate.api.auth;

public record LoginResponse(
		String accessToken,
		String tokenType,
		long expiresIn
) {
}
