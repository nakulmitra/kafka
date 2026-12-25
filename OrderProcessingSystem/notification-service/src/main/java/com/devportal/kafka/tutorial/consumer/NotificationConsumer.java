package com.devportal.kafka.tutorial.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.service.NotificationService;

import tools.jackson.databind.ObjectMapper;

@Component
public class NotificationConsumer {
	private final NotificationService service;
	private final ObjectMapper mapper = new ObjectMapper();

	public NotificationConsumer(NotificationService s) {
		service = s;
	}

	private void consume(String json) throws Exception {
		service.record(mapper.readValue(json, OrderEvent.class));
	}

	@KafkaListener(topics = { "order-created", "payment-completed", "payment-failed", "inventory-reserved",
			"inventory-rejected", "payment-refunded" }, groupId = "notification-group")
	public void onEvent(String json) throws Exception {
		consume(json);
	}
}
