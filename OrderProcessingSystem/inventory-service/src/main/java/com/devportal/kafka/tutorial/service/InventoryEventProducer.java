package com.devportal.kafka.tutorial.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.devportal.kafka.tutorial.event.OrderEvent;

import tools.jackson.databind.ObjectMapper;

@Service
public class InventoryEventProducer {
	private final KafkaTemplate<String, String> kafka;
	private final ObjectMapper mapper = new ObjectMapper();

	public InventoryEventProducer(KafkaTemplate<String, String> k) {
		kafka = k;
	}

	public void publish(String topic, OrderEvent e) {
		try {
			kafka.send(topic, String.valueOf(e.orderId), mapper.writeValueAsString(e)).get();
		} catch (Exception ex) {
			throw new RuntimeException("Kafka publish failed: " + topic, ex);
		}
	}
}
