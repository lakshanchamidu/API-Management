package com.nexusgate.infrastructure.api;

import com.nexusgate.application.api.ApiKeyRepository;
import com.nexusgate.domain.api.ApiKey;
import java.util.UUID;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Repository
public class R2dbcApiKeyRepository implements ApiKeyRepository {

	private final DatabaseClient databaseClient;

	public R2dbcApiKeyRepository(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<ApiKey> save(UUID apiId, String keyPrefix, String keyHash) {
		return databaseClient.sql("""
				INSERT INTO api_keys (api_id, key_prefix, key_hash)
				VALUES (:apiId, :keyPrefix, :keyHash)
				RETURNING id, api_id, key_prefix, created_at, expires_at, revoked_at
				""")
				.bind("apiId", apiId)
				.bind("keyPrefix", keyPrefix)
				.bind("keyHash", keyHash)
				.map((row, metadata) -> new ApiKey(
						row.get("id", UUID.class),
						row.get("api_id", UUID.class),
						row.get("key_prefix", String.class),
						row.get("created_at", java.time.Instant.class),
						row.get("expires_at", java.time.Instant.class),
						row.get("revoked_at", java.time.Instant.class)
				))
				.one();
	}

	@Override
	public Mono<Boolean> revoke(UUID apiId, UUID keyId) {
		return databaseClient.sql("""
				UPDATE api_keys
				SET revoked_at = CURRENT_TIMESTAMP
				WHERE id = :keyId AND api_id = :apiId AND revoked_at IS NULL
				""")
				.bind("keyId", keyId)
				.bind("apiId", apiId)
				.fetch()
				.rowsUpdated()
				.map(rowsUpdated -> rowsUpdated > 0);
	}

	@Override
	public Flux<ApiKey> findByApiId(UUID apiId) {
		return databaseClient.sql("""
				SELECT id, api_id, key_prefix, created_at, expires_at, revoked_at
				FROM api_keys
				WHERE api_id = :apiId
				ORDER BY created_at DESC
				""")
				.bind("apiId", apiId)
				.map((row, metadata) -> new ApiKey(
						row.get("id", UUID.class),
						row.get("api_id", UUID.class),
						row.get("key_prefix", String.class),
						row.get("created_at", java.time.Instant.class),
						row.get("expires_at", java.time.Instant.class),
						row.get("revoked_at", java.time.Instant.class)
				))
				.all();
	}

	@Override
	public Mono<ApiKey> findActiveByHash(String keyHash) {
		return databaseClient.sql("""
				SELECT id, api_id, key_prefix, created_at, expires_at, revoked_at
				FROM api_keys
				WHERE key_hash = :keyHash
				  AND revoked_at IS NULL
				  AND (expires_at IS NULL OR expires_at > CURRENT_TIMESTAMP)
				""")
				.bind("keyHash", keyHash)
				.map((row, metadata) -> new ApiKey(
						row.get("id", UUID.class),
						row.get("api_id", UUID.class),
						row.get("key_prefix", String.class),
						row.get("created_at", java.time.Instant.class),
						row.get("expires_at", java.time.Instant.class),
						row.get("revoked_at", java.time.Instant.class)
				))
				.one();
	}
}
