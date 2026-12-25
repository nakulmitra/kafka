package com.devportal.kafka.tutorial.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devportal.kafka.tutorial.entity.Payment;
import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.repository.PaymentRepository;

@Service
public class PaymentService {
	private final PaymentRepository repository;
	private final PaymentEventProducer producer;

	public PaymentService(PaymentRepository r, PaymentEventProducer p) {
		repository = r;
		producer = p;
	}

	@Transactional
	public void process(OrderEvent incoming) {
		if (repository.findByOrderId(incoming.orderId).isPresent()) {
			System.out.println("Duplicate order event ignored for orderId=" + incoming.orderId);
			return;
		}
		Payment payment = new Payment();
		payment.setOrderId(incoming.orderId);
		payment.setAmount(incoming.amount);
		payment.setTransactionReference("TXN-" + UUID.randomUUID());
		// Demo rule: positive amounts up to 100000 succeed; larger amounts fail.
		boolean success = incoming.amount != null && incoming.amount > 0 && incoming.amount <= 100000;
		payment.setPaymentStatus(success ? "COMPLETED" : "FAILED");
		repository.saveAndFlush(payment);

		OrderEvent result = copy(incoming);
		result.eventId = UUID.randomUUID().toString();
		result.eventType = success ? "PAYMENT_COMPLETED" : "PAYMENT_FAILED";
		result.status = success ? "COMPLETED" : "FAILED";
		result.message = success ? "Payment processed successfully" : "Payment declined by demo rule";
		producer.publish(success ? "payment-completed" : "payment-failed", result);
	}

	@Transactional
	public void refund(OrderEvent incoming) {
		Payment payment = repository.findByOrderId(incoming.orderId).orElse(null);
		if (payment == null || "REFUNDED".equals(payment.getPaymentStatus()))
			return;
		payment.setPaymentStatus("REFUNDED");
		repository.save(payment);
		OrderEvent result = copy(incoming);
		result.eventId = UUID.randomUUID().toString();
		result.eventType = "PAYMENT_REFUNDED";
		result.status = "REFUNDED";
		result.message = "Simulated refund completed";
		producer.publish("payment-refunded", result);
	}

	private OrderEvent copy(OrderEvent e) {
		OrderEvent x = new OrderEvent();
		x.orderId = e.orderId;
		x.customerId = e.customerId;
		x.productId = e.productId;
		x.quantity = e.quantity;
		x.amount = e.amount;
		return x;
	}
}
