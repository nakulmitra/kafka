package com.devportal.kafka.tutorial.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.devportal.kafka.tutorial.event.OrderEvent;

import tools.jackson.databind.ObjectMapper;

@Service
public class KafkaEventProducer {

	private final KafkaTemplate<String, String> kafkaTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public KafkaEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
		super();
		this.kafkaTemplate = kafkaTemplate;
	}

	public void publish(String topic, OrderEvent event) {
		try {
			String json = objectMapper.writeValueAsString(event);
			kafkaTemplate.send(topic, String.valueOf(event.orderId), json).get();
			System.out.println("Published event to topic " + topic + ": " + json);
		} catch (Exception e) {
			throw new RuntimeException("Could not publish event to " + topic, e);
		}
	}

}
