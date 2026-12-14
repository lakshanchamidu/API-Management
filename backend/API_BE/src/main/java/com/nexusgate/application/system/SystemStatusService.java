package com.nexusgate.application.system;

import com.nexusgate.api.system.dto.SystemStatusResponse;
import java.time.Clock;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SystemStatusService {

	private final Clock clock;
	private final String serviceName;

	public SystemStatusService(
			Clock clock,
			@Value("${spring.application.name:nexusgate-management}") String serviceName
	) {
		this.clock = clock;
		this.serviceName = serviceName;
	}

	public SystemStatusResponse getStatus() {
		return new SystemStatusResponse("UP", serviceName, Instant.now(clock));
	}
}
