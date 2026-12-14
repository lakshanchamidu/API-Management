package com.nexusgate.application.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

class UserRoleServiceTest {

	private final UserRepository repository = mock(UserRepository.class);
	private final UserRoleService service = new UserRoleService(repository);

	@Test
	void normalizesAndUpdatesTheRole() {
		UUID userId = UUID.randomUUID();
		User user = new User(
				userId, "ada@example.com", "Ada Lovelace", "hash", "ADMIN",
				Instant.parse("2026-01-01T00:00:00Z")
		);
		when(repository.updateRole(userId, "ADMIN")).thenReturn(Mono.just(user));

		User result = service.updateRole(userId, " admin ").block();

		assertThat(result.role()).isEqualTo("ADMIN");
	}
}
