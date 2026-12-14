package com.nexusgate.api.user;

import com.nexusgate.domain.user.User;
import com.nexusgate.application.user.UserRoleService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users")
public class UserRoleController {

	private final UserRoleService userRoleService;

	public UserRoleController(UserRoleService userRoleService) {
		this.userRoleService = userRoleService;
	}

	@PutMapping(value = "/{userId}/role", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Mono<UserProfileResponse> updateRole(
			@PathVariable UUID userId,
			@Valid @RequestBody RoleUpdateRequest request
	) {
		return userRoleService.updateRole(userId, request.role()).map(UserProfileResponse::from);
	}
}
