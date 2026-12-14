package com.nexusgate.api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(
		@NotBlank @Email @Size(max = 320) String email,
		@NotBlank @Size(min = 2, max = 100) String displayName,
		@NotBlank @Size(min = 8, max = 72) String password
) {
}
