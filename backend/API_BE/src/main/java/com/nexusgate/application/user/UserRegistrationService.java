package com.nexusgate.application.user;

import com.nexusgate.domain.user.User;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserRegistrationService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserRegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Mono<User> register(String email, String displayName, String rawPassword) {
		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		return userRepository.existsByEmail(normalizedEmail)
				.flatMap(exists -> exists
						? Mono.error(new UserAlreadyExistsException())
						: userRepository.save(
								normalizedEmail,
							displayName.trim(),
							passwordEncoder.encode(rawPassword)
						));
	}
}
