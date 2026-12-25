package com.devportal.kafka.tutorial.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.devportal.kafka.tutorial.event.OrderEvent;

import tools.jackson.databind.ObjectMapper;

@Service
public class PaymentEventProducer {
	private final KafkaTemplate<String, String> kafka;
	private final ObjectMapper mapper = new ObjectMapper();

	public PaymentEventProducer(KafkaTemplate<String, String> kafka) {
		this.kafka = kafka;
	}

	public void publish(String topic, OrderEvent event) {
		try {
			kafka.send(topic, String.valueOf(event.orderId), mapper.writeValueAsString(event)).get();
		} catch (Exception e) {
			throw new RuntimeException("Kafka publish failed: " + topic, e);
		}
	}
}
