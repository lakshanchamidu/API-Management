package com.nexusgate.application.api;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TargetUrlValidatorTest {

	private final TargetUrlValidator validator = new TargetUrlValidator();

	@Test
	void acceptsPublicHttpAndHttpsTargets() {
		assertThatCode(() -> validator.validate("https://api.example.com/v1")).doesNotThrowAnyException();
	}

	@Test
	void rejectsPrivateAndCredentialBearingTargets() {
		assertThatThrownBy(() -> validator.validate("http://127.0.0.1:8080/admin"))
				.isInstanceOf(InvalidTargetUrlException.class);
		assertThatThrownBy(() -> validator.validate("https://user:password@example.com/api"))
				.isInstanceOf(InvalidTargetUrlException.class);
	}
}
