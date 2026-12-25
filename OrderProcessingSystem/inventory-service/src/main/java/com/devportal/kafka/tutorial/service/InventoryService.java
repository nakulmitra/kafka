package com.devportal.kafka.tutorial.service;

import com.devportal.kafka.tutorial.dto.ProductRequest;
import com.devportal.kafka.tutorial.entity.*;
import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class InventoryService {
	private final ProductRepository products;
	private final ReservationRepository reservations;
	private final InventoryEventProducer producer;

	public InventoryService(ProductRepository p, ReservationRepository r, InventoryEventProducer e) {
		products = p;
		reservations = r;
		producer = e;
	}

	@Transactional
	public Product addOrUpdate(ProductRequest request) {
		if (request.productId == null || request.availableQuantity == null || request.availableQuantity < 0)
			throw new IllegalArgumentException("productId and non-negative availableQuantity are required");
		Product p = products.findById(request.productId).orElse(new Product());
		p.setProductId(request.productId);
		p.setProductName(request.productName);
		p.setAvailableQuantity(request.availableQuantity);
		return products.save(p);
	}

	@Transactional
	public void reserve(OrderEvent event) {
		if (reservations.findByOrderId(event.orderId).isPresent()) {
			System.out.println("Duplicate inventory event ignored for orderId=" + event.orderId);
			return;
		}
		Product p = products.findByIdForUpdate(event.productId).orElse(null);
		boolean available = p != null && event.quantity != null && event.quantity > 0
				&& p.getAvailableQuantity() >= event.quantity;
		Reservation r = new Reservation();
		r.setOrderId(event.orderId);
		r.setProductId(event.productId);
		r.setQuantity(event.quantity);
		r.setReservationStatus(available ? "RESERVED" : "REJECTED");
		reservations.save(r);
		if (available) {
			p.setAvailableQuantity(p.getAvailableQuantity() - event.quantity);
			products.save(p);
		}
		OrderEvent result = new OrderEvent();
		result.eventId = UUID.randomUUID().toString();
		result.eventType = available ? "INVENTORY_RESERVED" : "INVENTORY_REJECTED";
		result.orderId = event.orderId;
		result.customerId = event.customerId;
		result.productId = event.productId;
		result.quantity = event.quantity;
		result.amount = event.amount;
		result.status = available ? "RESERVED" : "REJECTED";
		result.message = available ? "Inventory reserved" : "Insufficient stock or product not found";
		producer.publish(available ? "inventory-reserved" : "inventory-rejected", result);
	}

	public Product get(Long id) {
		return products.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
	}
}
