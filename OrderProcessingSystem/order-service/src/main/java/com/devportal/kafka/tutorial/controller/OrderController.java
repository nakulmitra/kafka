package com.devportal.kafka.tutorial.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devportal.kafka.tutorial.dto.CreateOrderRequest;
import com.devportal.kafka.tutorial.entity.Order;
import com.devportal.kafka.tutorial.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService service;

	public OrderController(OrderService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
		return ResponseEntity.accepted().body(service.createOrder(request));
	}

	@GetMapping("/{id}")
	public Order get(@PathVariable Long id) {
		return service.get(id);
	}

}
