package com.nexusgate.application.user;

import com.nexusgate.domain.user.User;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserRoleService {

	private final UserRepository userRepository;

	public UserRoleService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Mono<User> updateRole(UUID userId, String role) {
		return userRepository.updateRole(userId, role.trim().toUpperCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new UserNotFoundException()));
	}
}
