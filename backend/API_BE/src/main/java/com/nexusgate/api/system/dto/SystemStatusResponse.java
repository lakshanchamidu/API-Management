package com.nexusgate.api.system.dto;

import java.time.Instant;

public record SystemStatusResponse(
		String status,
		String service,
		Instant timestamp
) {
}
