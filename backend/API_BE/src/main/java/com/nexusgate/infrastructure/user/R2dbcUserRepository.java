package com.nexusgate.infrastructure.user;

import com.nexusgate.application.user.UserRepository;
import com.nexusgate.application.user.UserAlreadyExistsException;
import com.nexusgate.domain.user.User;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class R2dbcUserRepository implements UserRepository {

	private final DatabaseClient databaseClient;

	public R2dbcUserRepository(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<User> save(String email, String displayName, String passwordHash) {
		return databaseClient.sql("""
				INSERT INTO users (email, display_name, password_hash)
				VALUES (:email, :displayName, :passwordHash)
				RETURNING id, email, display_name, password_hash, role, created_at
				""")
				.bind("email", email)
				.bind("displayName", displayName)
				.bind("passwordHash", passwordHash)
				.map((row, metadata) -> new User(
						row.get("id", UUID.class),
						row.get("email", String.class),
						row.get("display_name", String.class),
						row.get("password_hash", String.class),
						row.get("role", String.class),
						row.get("created_at", java.time.Instant.class)
				))
				.one()
				.onErrorMap(DuplicateKeyException.class, exception ->
						new UserAlreadyExistsException());
	}

	@Override
	public Mono<Boolean> existsByEmail(String email) {
		return databaseClient.sql("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
				.bind("email", email)
				.map((row, metadata) -> Boolean.TRUE.equals(row.get(0, Boolean.class)))
				.one()
				.defaultIfEmpty(false);
	}

	@Override
	public Mono<User> findByEmail(String email) {
		return databaseClient.sql("""
				SELECT id, email, display_name, password_hash, role, created_at
				FROM users
				WHERE email = :email
				""")
				.bind("email", email)
				.map((row, metadata) -> new User(
						row.get("id", UUID.class),
						row.get("email", String.class),
						row.get("display_name", String.class),
						row.get("password_hash", String.class),
						row.get("role", String.class),
						row.get("created_at", java.time.Instant.class)
				))
				.one();
	}

	@Override
	public Mono<User> findById(UUID id) {
		return databaseClient.sql("""
				SELECT id, email, display_name, password_hash, role, created_at
				FROM users
				WHERE id = :id
				""")
				.bind("id", id)
				.map((row, metadata) -> new User(
						row.get("id", UUID.class),
						row.get("email", String.class),
						row.get("display_name", String.class),
						row.get("password_hash", String.class),
						row.get("role", String.class),
						row.get("created_at", java.time.Instant.class)
				))
				.one();
	}

	@Override
	public Mono<User> updateRole(UUID id, String role) {
		return databaseClient.sql("""
				UPDATE users
				SET role = :role
				WHERE id = :id
				RETURNING id, email, display_name, password_hash, role, created_at
				""")
				.bind("id", id)
				.bind("role", role)
				.map((row, metadata) -> new User(
						row.get("id", UUID.class),
						row.get("email", String.class),
						row.get("display_name", String.class),
						row.get("password_hash", String.class),
						row.get("role", String.class),
						row.get("created_at", java.time.Instant.class)
				))
				.one();
	}
}
