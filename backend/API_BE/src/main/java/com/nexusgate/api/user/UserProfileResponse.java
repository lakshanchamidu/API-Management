package com.nexusgate.api.user;

import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
		UUID id,
		String email,
		String displayName,
		String role,
		Instant createdAt
) {

	public static UserProfileResponse from(User user) {
		return new UserProfileResponse(user.id(), user.email(), user.displayName(), user.role(), user.createdAt());
	}
}
