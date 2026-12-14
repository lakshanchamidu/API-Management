package com.nexusgate.api.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ApiUpdateRequest(
		@NotBlank @Size(max = 150) String name,
		@Size(max = 2000) String description,
		@NotBlank @Size(max = 2048) String targetUrl,
		@NotBlank @Pattern(regexp = "ACTIVE|INACTIVE") String status
) {
}
