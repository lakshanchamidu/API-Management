package com.nexusgate.api.user;

import com.nexusgate.application.user.UserProfileService;
import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

	private final UserProfileService userProfileService;

	public UserProfileController(UserProfileService userProfileService) {
		this.userProfileService = userProfileService;
	}

	@GetMapping("/me")
	public Mono<UserProfileResponse> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
		return userProfileService.findById(UUID.fromString(jwt.getSubject()))
				.map(UserProfileResponse::from);
	}
}
