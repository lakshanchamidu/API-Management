package com.nexusgate.application.auth;

import com.nexusgate.application.user.InvalidCredentialsException;
import com.nexusgate.application.user.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class AuthenticationService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokenService;

	public AuthenticationService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			JwtTokenService jwtTokenService
	) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenService = jwtTokenService;
	}

	public Mono<JwtTokenService.TokenResult> authenticate(String email, String rawPassword) {
		return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
				.switchIfEmpty(Mono.error(new InvalidCredentialsException()))
				.flatMap(user -> passwordEncoder.matches(rawPassword, user.passwordHash())
						? Mono.just(jwtTokenService.issueToken(user))
						: Mono.error(new InvalidCredentialsException()));
	}
}
