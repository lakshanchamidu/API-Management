package com.nexusgate.application.user;

import com.nexusgate.domain.user.User;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserProfileService {

	private final UserRepository userRepository;

	public UserProfileService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Mono<User> findById(UUID id) {
		return userRepository.findById(id)
				.switchIfEmpty(Mono.error(new UserNotFoundException()));
	}
}
