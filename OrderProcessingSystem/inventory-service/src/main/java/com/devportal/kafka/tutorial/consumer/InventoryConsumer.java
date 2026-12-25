package com.devportal.kafka.tutorial.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.service.InventoryService;

import tools.jackson.databind.ObjectMapper;

@Component
public class InventoryConsumer {
	private final InventoryService service;
	private final ObjectMapper mapper = new ObjectMapper();

	public InventoryConsumer(InventoryService s) {
		service = s;
	}

	@KafkaListener(topics = "payment-completed", groupId = "inventory-group")
	public void paymentCompleted(String json) throws Exception {
		service.reserve(mapper.readValue(json, OrderEvent.class));
	}
}
