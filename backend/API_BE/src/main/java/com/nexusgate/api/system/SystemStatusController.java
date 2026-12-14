package com.nexusgate.api.system;

import com.nexusgate.api.system.dto.SystemStatusResponse;
import com.nexusgate.application.system.SystemStatusService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/system")
public class SystemStatusController {

	private final SystemStatusService systemStatusService;

	public SystemStatusController(SystemStatusService systemStatusService) {
		this.systemStatusService = systemStatusService;
	}

	@GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
	public Mono<SystemStatusResponse> getStatus() {
		return Mono.just(systemStatusService.getStatus());
	}
}
