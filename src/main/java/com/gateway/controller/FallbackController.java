package com.gateway.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class FallbackController {

	// Uses @RequestMapping so it catches GET, POST, PUT, DELETE requests alike
	@RequestMapping("/fallback/service1")
	public Mono<ResponseEntity<Map<String, String>>> service1Fallback() {
		Map<String, String> response = Map.of("status", "503", "message",
				"Service 1 is currently unavailable. Please try again later.");
		return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response));
	}
}
