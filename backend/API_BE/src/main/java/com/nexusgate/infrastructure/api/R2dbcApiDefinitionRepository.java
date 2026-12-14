package com.nexusgate.infrastructure.api;

import com.nexusgate.application.api.ApiAlreadyExistsException;
import com.nexusgate.application.api.ApiDefinitionRepository;
import com.nexusgate.domain.api.ApiDefinition;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Repository
public class R2dbcApiDefinitionRepository implements ApiDefinitionRepository {

	private final DatabaseClient databaseClient;

	public R2dbcApiDefinitionRepository(DatabaseClient databaseClient) {
		this.databaseClient = databaseClient;
	}

	@Override
	public Mono<ApiDefinition> save(String name, String slug, String description, String targetUrl) {
		var query = databaseClient.sql("""
				INSERT INTO api_definitions (name, slug, description, target_url)
				VALUES (:name, :slug, :description, :targetUrl)
				RETURNING id, name, slug, description, target_url, status, created_at, updated_at
				""")
				.bind("name", name)
				.bind("slug", slug)
				.bind("targetUrl", targetUrl);
		query = description == null ? query.bindNull("description", String.class) : query.bind("description", description);
		return query.map((row, metadata) -> new ApiDefinition(
				row.get("id", UUID.class),
				row.get("name", String.class),
				row.get("slug", String.class),
				row.get("description", String.class),
				row.get("target_url", String.class),
				row.get("status", String.class),
				row.get("created_at", java.time.Instant.class),
				row.get("updated_at", java.time.Instant.class)
		)).one().onErrorMap(DuplicateKeyException.class, exception -> new ApiAlreadyExistsException());
	}

	@Override
	public Mono<Boolean> existsBySlug(String slug) {
		return databaseClient.sql("SELECT EXISTS(SELECT 1 FROM api_definitions WHERE slug = :slug)")
				.bind("slug", slug)
				.map((row, metadata) -> Boolean.TRUE.equals(row.get(0, Boolean.class)))
				.one()
				.defaultIfEmpty(false);
	}

	@Override
	public Flux<ApiDefinition> findAll() {
		return databaseClient.sql("""
				SELECT id, name, slug, description, target_url, status, created_at, updated_at
				FROM api_definitions
				ORDER BY created_at DESC
				""")
				.map((row, metadata) -> new ApiDefinition(
						row.get("id", UUID.class),
						row.get("name", String.class),
						row.get("slug", String.class),
						row.get("description", String.class),
						row.get("target_url", String.class),
						row.get("status", String.class),
						row.get("created_at", java.time.Instant.class),
						row.get("updated_at", java.time.Instant.class)
				))
				.all();
	}

	@Override
	public Mono<ApiDefinition> findBySlug(String slug) {
		return databaseClient.sql("""
				SELECT id, name, slug, description, target_url, status, created_at, updated_at
				FROM api_definitions
				WHERE slug = :slug
				""")
				.bind("slug", slug)
				.map((row, metadata) -> new ApiDefinition(
						row.get("id", UUID.class),
						row.get("name", String.class),
						row.get("slug", String.class),
						row.get("description", String.class),
						row.get("target_url", String.class),
						row.get("status", String.class),
						row.get("created_at", java.time.Instant.class),
						row.get("updated_at", java.time.Instant.class)
				))
				.one();
	}

	@Override
	public Mono<ApiDefinition> updateBySlug(
			String slug,
			String name,
			String description,
			String targetUrl,
			String status
	) {
		var query = databaseClient.sql("""
				UPDATE api_definitions
				SET name = :name,
				    description = :description,
				    target_url = :targetUrl,
				    status = :status,
				    updated_at = CURRENT_TIMESTAMP
				WHERE slug = :slug
				RETURNING id, name, slug, description, target_url, status, created_at, updated_at
				""")
				.bind("slug", slug)
				.bind("name", name)
				.bind("targetUrl", targetUrl)
				.bind("status", status);
		query = description == null ? query.bindNull("description", String.class) : query.bind("description", description);
		return query.map((row, metadata) -> new ApiDefinition(
				row.get("id", UUID.class),
				row.get("name", String.class),
				row.get("slug", String.class),
				row.get("description", String.class),
				row.get("target_url", String.class),
				row.get("status", String.class),
				row.get("created_at", java.time.Instant.class),
				row.get("updated_at", java.time.Instant.class)
		)).one();
	}

	@Override
	public Mono<Boolean> deleteBySlug(String slug) {
		return databaseClient.sql("DELETE FROM api_definitions WHERE slug = :slug")
				.bind("slug", slug)
				.fetch()
				.rowsUpdated()
				.map(rowsUpdated -> rowsUpdated > 0);
	}
}
