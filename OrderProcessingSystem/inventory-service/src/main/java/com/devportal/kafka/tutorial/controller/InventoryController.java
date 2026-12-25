package com.devportal.kafka.tutorial.controller;

import com.devportal.kafka.tutorial.dto.ProductRequest;
import com.devportal.kafka.tutorial.entity.Product;
import com.devportal.kafka.tutorial.service.InventoryService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
	private final InventoryService service;

	public InventoryController(InventoryService s) {
		service = s;
	}

	@PostMapping("/products")
	public Product add(@RequestBody ProductRequest r) {
		return service.addOrUpdate(r);
	}

	@GetMapping("/products/{id}")
	public Product get(@PathVariable Long id) {
		return service.get(id);
	}
}
