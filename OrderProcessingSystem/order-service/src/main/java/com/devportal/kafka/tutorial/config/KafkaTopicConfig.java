package com.devportal.kafka.tutorial.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

	@Bean
	public NewTopic orderCreated() {
		return TopicBuilder.name("order-created").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic paymentCompleted() {
		return TopicBuilder.name("payment-completed").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic paymentFailed() {
		return TopicBuilder.name("payment-failed").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic inventoryReserved() {
		return TopicBuilder.name("inventory-reserved").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic inventoryRejected() {
		return TopicBuilder.name("inventory-rejected").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic paymentRefunded() {
		return TopicBuilder.name("payment-refunded").partitions(3).replicas(1).build();
	}

}
