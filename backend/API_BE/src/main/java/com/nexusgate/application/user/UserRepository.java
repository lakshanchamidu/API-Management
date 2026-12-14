package com.nexusgate.application.user;

import com.nexusgate.domain.user.User;
import reactor.core.publisher.Mono;
import java.util.UUID;

public interface UserRepository {

	Mono<User> save(String email, String displayName, String passwordHash);

	Mono<Boolean> existsByEmail(String email);

	Mono<User> findByEmail(String email);

	Mono<User> findById(UUID id);

	Mono<User> updateRole(UUID id, String role);
}
