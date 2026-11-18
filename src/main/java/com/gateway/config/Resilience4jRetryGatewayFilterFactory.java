package com.gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import reactor.core.publisher.Mono;

@Component
public class Resilience4jRetryGatewayFilterFactory
		extends AbstractGatewayFilterFactory<Resilience4jRetryGatewayFilterFactory.Config> {

	private final RetryRegistry retryRegistry;

	public Resilience4jRetryGatewayFilterFactory(RetryRegistry retryRegistry) {
		super(Config.class);
		this.retryRegistry = retryRegistry;
	}

	@Override
	public GatewayFilter apply(Config config) {
		Retry retry = retryRegistry.retry(config.getName());

		return (exchange, chain) -> chain.filter(exchange).then(Mono.defer(() -> {
			HttpStatusCode status = exchange.getResponse().getStatusCode();
			if (status != null && status.is5xxServerError()) {
				exchange.getResponse().setStatusCode(null);
				// Explicit <Void> type witness fixes the Mono<Object> vs Mono<Void> mismatch
				return Mono.<Void>error(new ResponseStatusException(status, "Downstream 5xx error"));
			}
			return Mono.empty();
		})).transformDeferred(RetryOperator.of(retry));
	}

	public static class Config {
		private String name = "default";

		public String getName() {
			
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}
	}

}