package com.nexusgate.domain.user;

import java.time.Instant;
import java.util.UUID;

public record User(
		UUID id,
		String email,
		String displayName,
		String passwordHash,
		String role,
		Instant createdAt
) {
}
