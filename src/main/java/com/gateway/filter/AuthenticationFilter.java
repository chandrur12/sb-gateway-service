package com.gateway.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

	@Autowired
	@Qualifier("loadBalancedWebClientBuilder")
	private WebClient.Builder webClientBuilder;

	public AuthenticationFilter() {
		super(Config.class);
	}

	@Override
	public GatewayFilter apply(Config config) {
		return (exchange, chain) -> {
			ServerHttpRequest request = exchange.getRequest();

			// 1. Ensure Authorization header exists
			if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
				return onError(exchange, HttpStatus.UNAUTHORIZED);
			}

			String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
			if (authHeader == null || !authHeader.startsWith("Bearer ")) {
				return onError(exchange, HttpStatus.UNAUTHORIZED);
			}

			// 2. Call sb-auth asynchronously to validate the token
			return webClientBuilder.build().get().uri("http://SB-AUTH/auth/validate")
					.header(HttpHeaders.AUTHORIZATION, authHeader).retrieve().toBodilessEntity().flatMap(response -> {
						// 3. Token is valid. Forward the request (with original Authorization header)
						// to sb-service1
						return chain.filter(exchange);
					}).onErrorResume(error -> {
						// 4. sb-auth returned 401 or failed
						return onError(exchange, HttpStatus.UNAUTHORIZED);
					});
		};
	}

	private Mono<Void> onError(ServerWebExchange exchange, HttpStatus status) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(status);
		return response.setComplete();
	}

	public static class Config {
	}
}
