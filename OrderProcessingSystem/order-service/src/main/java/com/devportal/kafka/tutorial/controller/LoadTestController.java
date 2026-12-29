package com.devportal.kafka.tutorial.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devportal.kafka.tutorial.service.LoadTestService;

@RestController
@RequestMapping("/api/orders")
public class LoadTestController {

	private final LoadTestService loadTestService;

	public LoadTestController(LoadTestService loadTestService) {
		this.loadTestService = loadTestService;
	}

	@PostMapping("/load-test")
	public ResponseEntity<Map<String, Object>> runLoadTest() throws Exception {
		return ResponseEntity.ok(loadTestService.executeLoadTest());
	}
}
