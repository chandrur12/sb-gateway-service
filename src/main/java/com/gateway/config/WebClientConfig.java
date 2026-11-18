package com.gateway.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

	// Used by Eureka Client internally (NOT load-balanced)
	@Bean
	@Primary
	public WebClient.Builder defaultWebClientBuilder() {
		return WebClient.builder();
	}

	// Used by your AuthenticationFilter to resolve lb://SB-AUTH
	@Bean
	@LoadBalanced
	@Qualifier("loadBalancedWebClientBuilder")
	public WebClient.Builder loadBalancedWebClientBuilder() {
		return WebClient.builder();
	}
}
