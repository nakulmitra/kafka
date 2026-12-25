package com.devportal.kafka.tutorial.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.service.PaymentService;

import tools.jackson.databind.ObjectMapper;

@Component
public class PaymentConsumer {
	private final PaymentService service;
	private final ObjectMapper mapper = new ObjectMapper();

	public PaymentConsumer(PaymentService s) {
		service = s;
	}

	@KafkaListener(topics = "order-created", groupId = "payment-group")
	public void orderCreated(String json) throws Exception {
		service.process(mapper.readValue(json, OrderEvent.class));
	}

	@KafkaListener(topics = "inventory-rejected", groupId = "payment-group")
	public void inventoryRejected(String json) throws Exception {
		service.refund(mapper.readValue(json, OrderEvent.class));
	}
}
