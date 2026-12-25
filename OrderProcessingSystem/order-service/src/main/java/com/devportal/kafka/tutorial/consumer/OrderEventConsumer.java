package com.devportal.kafka.tutorial.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.service.OrderService;

import tools.jackson.databind.ObjectMapper;

@Component
public class OrderEventConsumer {

	private final OrderService service;
	private final ObjectMapper mapper = new ObjectMapper();

	public OrderEventConsumer(OrderService service) {
		super();
		this.service = service;
	}

	@KafkaListener(topics = "payment-completed", groupId = "order-group")
    public void paymentCompleted(String json) throws Exception {
        OrderEvent e = mapper.readValue(json, OrderEvent.class);
        service.updatePayment(e.orderId, "COMPLETED");
    }

    @KafkaListener(topics = "payment-failed", groupId = "order-group")
    public void paymentFailed(String json) throws Exception {
        OrderEvent e = mapper.readValue(json, OrderEvent.class);
        service.updatePayment(e.orderId, "FAILED");
    }

    @KafkaListener(topics = "inventory-reserved", groupId = "order-group")
    public void inventoryReserved(String json) throws Exception {
        OrderEvent e = mapper.readValue(json, OrderEvent.class);
        service.updateInventory(e.orderId, "RESERVED");
    }

    @KafkaListener(topics = "inventory-rejected", groupId = "order-group")
    public void inventoryRejected(String json) throws Exception {
        OrderEvent e = mapper.readValue(json, OrderEvent.class);
        service.updateInventory(e.orderId, "REJECTED");
    }

    @KafkaListener(topics = "payment-refunded", groupId = "order-group")
    public void paymentRefunded(String json) throws Exception {
        OrderEvent e = mapper.readValue(json, OrderEvent.class);
        service.markRefunded(e.orderId);
    }
    
}
