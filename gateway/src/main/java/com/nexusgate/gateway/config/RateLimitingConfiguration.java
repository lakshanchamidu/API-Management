package com.nexusgate.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitingConfiguration {

	@Bean
	RedisRateLimiter redisRateLimiter(
			@Value("${nexusgate.gateway.rate-limit.replenish-rate}") int replenishRate,
			@Value("${nexusgate.gateway.rate-limit.burst-capacity}") int burstCapacity
	) {
		return new RedisRateLimiter(replenishRate, burstCapacity);
	}

	@Bean
	KeyResolver ipAndRouteKeyResolver() {
		return exchange -> {
			String clientAddress = exchange.getRequest().getRemoteAddress() == null
					? "unknown"
					: exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
			String routeId = exchange.getAttributeOrDefault(
					ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR, "unknown-route"
			).toString();
			return Mono.just(routeId + ":" + clientAddress);
		};
	}
}
