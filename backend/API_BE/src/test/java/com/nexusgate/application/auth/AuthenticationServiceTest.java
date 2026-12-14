package com.nexusgate.application.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.application.user.UserRepository;
import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

class AuthenticationServiceTest {

	private final UserRepository userRepository = mock(UserRepository.class);
	private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
	private final JwtTokenService jwtTokenService = mock(JwtTokenService.class);
	private final AuthenticationService service = new AuthenticationService(
			userRepository,
			passwordEncoder,
			jwtTokenService
	);

	@Test
	void authenticatesUsingTheStoredPasswordHash() {
		User user = new User(
				UUID.randomUUID(),
				"user@example.com",
				"Ada Lovelace",
				"bcrypt-hash",
				"USER",
				Instant.parse("2026-01-01T00:00:00Z")
		);
		JwtTokenService.TokenResult token = new JwtTokenService.TokenResult("jwt-token", 900);
		when(userRepository.findByEmail("user@example.com")).thenReturn(Mono.just(user));
		when(passwordEncoder.matches("Password123", "bcrypt-hash")).thenReturn(true);
		when(jwtTokenService.issueToken(user)).thenReturn(token);

		JwtTokenService.TokenResult result = service.authenticate(" USER@EXAMPLE.COM ", "Password123").block();

		assertThat(result).isEqualTo(token);
	}
}
