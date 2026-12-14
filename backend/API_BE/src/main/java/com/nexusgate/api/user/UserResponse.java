package com.nexusgate.api.user;

import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
		UUID id,
		String email,
		String displayName,
		String role,
		Instant createdAt
) {

	public static UserResponse from(User user) {
		return new UserResponse(user.id(), user.email(), user.displayName(), user.role(), user.createdAt());
	}
}
