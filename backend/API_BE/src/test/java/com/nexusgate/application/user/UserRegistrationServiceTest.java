package com.nexusgate.application.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

class UserRegistrationServiceTest {

	private final UserRepository userRepository = Mockito.mock(UserRepository.class);
	private final PasswordEncoder passwordEncoder = Mockito.mock(PasswordEncoder.class);
	private final UserRegistrationService service = new UserRegistrationService(userRepository, passwordEncoder);

	@Test
	void normalizesEmailAndStoresOnlyTheEncodedPassword() {
		UUID userId = UUID.randomUUID();
		when(userRepository.existsByEmail("user@example.com")).thenReturn(Mono.just(false));
		when(passwordEncoder.encode("Password123")).thenReturn("bcrypt-hash");
		when(userRepository.save("user@example.com", "Ada Lovelace", "bcrypt-hash"))
				.thenReturn(Mono.just(new User(
						userId,
						"user@example.com",
						"Ada Lovelace",
						"bcrypt-hash",
						"USER",
						Instant.parse("2026-01-01T00:00:00Z")
				)));

		User result = service.register(" USER@EXAMPLE.COM ", " Ada Lovelace ", "Password123").block();

		assertThat(result.id()).isEqualTo(userId);
		assertThat(result.passwordHash()).isEqualTo("bcrypt-hash");
		verify(passwordEncoder).encode("Password123");
	}
}
