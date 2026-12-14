package com.nexusgate.api.analytics;

import com.nexusgate.domain.analytics.UsageMetric;
import java.time.LocalDate;

public record UsageMetricResponse(
		LocalDate metricDate,
		String requestPath,
		String httpMethod,
		int responseStatus,
		long requestCount,
		long totalDurationMs
) {

	public static UsageMetricResponse from(UsageMetric metric) {
		return new UsageMetricResponse(
				metric.metricDate(), metric.requestPath(), metric.httpMethod(),
				metric.responseStatus(), metric.requestCount(), metric.totalDurationMs()
		);
	}
}
