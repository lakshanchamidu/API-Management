package com.nexusgate.application.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

class UserProfileServiceTest {

	private final UserRepository repository = mock(UserRepository.class);
	private final UserProfileService service = new UserProfileService(repository);

	@Test
	void returnsTheProfileForTheAuthenticatedUserId() {
		UUID userId = UUID.randomUUID();
		User user = new User(
				userId, "ada@example.com", "Ada Lovelace", "bcrypt-hash", "USER",
				Instant.parse("2026-01-01T00:00:00Z")
		);
		when(repository.findById(userId)).thenReturn(Mono.just(user));

		User result = service.findById(userId).block();

		assertThat(result).isEqualTo(user);
	}
}
