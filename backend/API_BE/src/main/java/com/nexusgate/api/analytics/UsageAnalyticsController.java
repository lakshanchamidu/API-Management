package com.nexusgate.api.analytics;

import com.nexusgate.application.analytics.UsageMetricsRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/analytics")
public class UsageAnalyticsController {

	private final UsageMetricsRepository usageMetricsRepository;

	public UsageAnalyticsController(UsageMetricsRepository usageMetricsRepository) {
		this.usageMetricsRepository = usageMetricsRepository;
	}

	@GetMapping(value = "/usage", produces = MediaType.APPLICATION_JSON_VALUE)
	public Flux<UsageMetricResponse> findRecentUsage() {
		return usageMetricsRepository.findRecent().map(UsageMetricResponse::from);
	}
}
