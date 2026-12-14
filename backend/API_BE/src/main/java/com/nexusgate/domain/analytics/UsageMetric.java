package com.nexusgate.domain.analytics;

import java.time.LocalDate;

public record UsageMetric(
		LocalDate metricDate,
		String requestPath,
		String httpMethod,
		int responseStatus,
		long requestCount,
		long totalDurationMs
) {
}
