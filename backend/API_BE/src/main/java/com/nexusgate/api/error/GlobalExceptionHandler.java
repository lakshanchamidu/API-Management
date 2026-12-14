package com.nexusgate.api.error;

import com.nexusgate.application.user.UserAlreadyExistsException;
import com.nexusgate.application.user.InvalidCredentialsException;
import com.nexusgate.application.user.UserNotFoundException;
import com.nexusgate.application.api.ApiAlreadyExistsException;
import com.nexusgate.application.api.InvalidTargetUrlException;
import com.nexusgate.application.api.ApiNotFoundException;
import com.nexusgate.application.api.ApiKeyNotFoundException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private final Clock clock;

	public GlobalExceptionHandler(Clock clock) {
		this.clock = clock;
	}

	@ExceptionHandler(WebExchangeBindException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationError(
			WebExchangeBindException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				"VALIDATION_ERROR",
				"Request validation failed",
				exchange
		);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiErrorResponse> handleResponseStatusError(
			ResponseStatusException exception,
			ServerWebExchange exchange
	) {
		HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
		String message = exception.getReason() == null ? "Request failed" : exception.getReason();
		return buildResponse(status, "HTTP_ERROR", message, exchange);
	}

	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<ApiErrorResponse> handleDuplicateUser(
			UserAlreadyExistsException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(
				HttpStatus.CONFLICT,
				"USER_ALREADY_EXISTS",
				"A user with this email already exists",
				exchange
		);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(
			InvalidCredentialsException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(
				HttpStatus.UNAUTHORIZED,
				"INVALID_CREDENTIALS",
				"Invalid email or password",
				exchange
		);
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleUserNotFound(
			UserNotFoundException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User was not found", exchange);
	}

	@ExceptionHandler(ApiAlreadyExistsException.class)
	public ResponseEntity<ApiErrorResponse> handleDuplicateApi(
			ApiAlreadyExistsException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(HttpStatus.CONFLICT, "API_ALREADY_EXISTS", "An API with this slug already exists", exchange);
	}

	@ExceptionHandler(InvalidTargetUrlException.class)
	public ResponseEntity<ApiErrorResponse> handleInvalidTargetUrl(
			InvalidTargetUrlException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(HttpStatus.BAD_REQUEST, "INVALID_TARGET_URL", "The target URL is not allowed", exchange);
	}

	@ExceptionHandler(ApiNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleApiNotFound(
			ApiNotFoundException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(HttpStatus.NOT_FOUND, "API_NOT_FOUND", "API definition was not found", exchange);
	}

	@ExceptionHandler(ApiKeyNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleApiKeyNotFound(
			ApiKeyNotFoundException exception,
			ServerWebExchange exchange
	) {
		return buildResponse(HttpStatus.NOT_FOUND, "API_KEY_NOT_FOUND", "API key was not found", exchange);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedError(
			Exception exception,
			ServerWebExchange exchange
	) {
		return buildResponse(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"INTERNAL_SERVER_ERROR",
				"An unexpected error occurred",
				exchange
		);
	}

	private ResponseEntity<ApiErrorResponse> buildResponse(
			HttpStatus status,
			String code,
			String message,
			ServerWebExchange exchange
	) {
		ApiErrorResponse response = new ApiErrorResponse(
				Instant.now(clock),
				status.value(),
				code,
				message,
				exchange.getRequest().getPath().value()
		);
		return ResponseEntity.status(status).body(response);
	}
}
