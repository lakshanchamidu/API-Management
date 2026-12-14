package com.nexusgate.api.user;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexusgate.application.user.UserRegistrationService;
import com.nexusgate.domain.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

class UserRegistrationControllerTest {

	private final UserRegistrationService service = mock(UserRegistrationService.class);
	private final WebTestClient webTestClient = WebTestClient
			.bindToController(new UserRegistrationController(service))
			.build();

	@Test
	void createsUserWithoutReturningThePassword() {
		UUID userId = UUID.randomUUID();
		when(service.register("user@example.com", "Ada Lovelace", "Password123"))
				.thenReturn(Mono.just(new User(
						userId,
						"user@example.com",
						"Ada Lovelace",
						"bcrypt-hash",
						"USER",
						Instant.parse("2026-01-01T00:00:00Z")
				)));

		webTestClient.post()
				.uri("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue("""
						{"email":"user@example.com","displayName":"Ada Lovelace","password":"Password123"}
						""")
				.exchange()
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.id").isEqualTo(userId.toString())
				.jsonPath("$.email").isEqualTo("user@example.com")
				.jsonPath("$.displayName").isEqualTo("Ada Lovelace")
				.jsonPath("$.role").isEqualTo("USER")
				.jsonPath("$.password").doesNotExist()
				.jsonPath("$.passwordHash").doesNotExist();
	}
}
