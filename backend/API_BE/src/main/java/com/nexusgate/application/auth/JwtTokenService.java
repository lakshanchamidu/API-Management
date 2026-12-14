package com.nexusgate.application.auth;

import com.nexusgate.domain.user.User;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

	private final JwtEncoder jwtEncoder;
	private final Clock clock;
	private final long expirationSeconds;

	public JwtTokenService(
			JwtEncoder jwtEncoder,
			Clock clock,
			@Value("${security.jwt.expiration-seconds:900}") long expirationSeconds
	) {
		this.jwtEncoder = jwtEncoder;
		this.clock = clock;
		this.expirationSeconds = expirationSeconds;
	}

	public TokenResult issueToken(User user) {
		Instant issuedAt = Instant.now(clock);
		Instant expiresAt = issuedAt.plus(expirationSeconds, ChronoUnit.SECONDS);
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.subject(user.id().toString())
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.claim("email", user.email())
				.claim("role", user.role())
				.build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(), claims
		)).getTokenValue();
		return new TokenResult(token, expirationSeconds);
	}

	public record TokenResult(String accessToken, long expiresIn) {
	}
}
