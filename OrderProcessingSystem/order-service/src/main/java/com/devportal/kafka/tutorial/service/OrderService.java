package com.devportal.kafka.tutorial.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.devportal.kafka.tutorial.dto.CreateOrderRequest;
import com.devportal.kafka.tutorial.entity.Order;
import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.repository.OrderRepository;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

	private final OrderRepository repository;
	private final KafkaEventProducer producer;

	public OrderService(OrderRepository repository, KafkaEventProducer producer) {
		super();
		this.repository = repository;
		this.producer = producer;
	}

	@Transactional
	public Order createOrder(CreateOrderRequest request) {
		if (request.customerId == null || request.productId == null || request.amount == null || request.amount <= 0
				|| request.quantity == null || request.quantity <= 0) {
			throw new IllegalArgumentException(
					"customerId, productId, positive quantity and positive amount are required");
		}

		Order order = new Order();
		order.setCustomerId(request.customerId);
		order.setProductId(request.productId);
		order.setQuantity(request.quantity);
		order.setAmount(request.amount);
		order.setOrderStatus("PENDING");
		order.setPaymentStatus("PENDING");
		order.setInventoryStatus("PENDING");
		order = repository.saveAndFlush(order);

		OrderEvent event = new OrderEvent();
		event.eventId = UUID.randomUUID().toString();
		event.eventType = "ORDER_CREATED";
		event.orderId = order.getId();
		event.customerId = order.getCustomerId();
		event.productId = order.getProductId();
		event.quantity = order.getQuantity();
		event.amount = order.getAmount();
		event.status = "PENDING";
		event.message = "New order created";

		producer.publish("order-created", event);
		return order;
	}

	public Order get(Long id) {
		return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
	}
	
	@Transactional
    public void updatePayment(Long orderId, String status) {
        repository.findById(orderId).ifPresent(order -> {
            order.setPaymentStatus(status);
            if ("FAILED".equals(status)) order.setOrderStatus("CANCELLED");
            if ("COMPLETED".equals(status) && "RESERVED".equals(order.getInventoryStatus()))
                order.setOrderStatus("CONFIRMED");
            repository.save(order);
        });
    }

    @Transactional
    public void updateInventory(Long orderId, String status) {
        repository.findById(orderId).ifPresent(order -> {
            order.setInventoryStatus(status);
            if ("RESERVED".equals(status) && "COMPLETED".equals(order.getPaymentStatus()))
                order.setOrderStatus("CONFIRMED");
            if ("REJECTED".equals(status)) order.setOrderStatus("REFUND_PENDING");
            repository.save(order);
        });
    }

    @Transactional
    public void markRefunded(Long orderId) {
        repository.findById(orderId).ifPresent(order -> {
            order.setPaymentStatus("REFUNDED");
            order.setOrderStatus("CANCELLED");
            repository.save(order);
        });
    }

}
