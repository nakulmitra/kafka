package com.devportal.kafka.tutorial.service;

import org.springframework.stereotype.Service;

import com.devportal.kafka.tutorial.entity.Notification;
import com.devportal.kafka.tutorial.event.OrderEvent;
import com.devportal.kafka.tutorial.repository.NotificationRepository;

@Service
public class NotificationService {
	private final NotificationRepository repository;

	public NotificationService(NotificationRepository r) {
		repository = r;
	}

	public void record(OrderEvent e) {
		Notification n = new Notification();
		n.setOrderId(e.orderId);
		n.setCustomerId(e.customerId);
		n.setEventType(e.eventType);
		n.setMessage(e.message);
		repository.save(n);
		System.out.println("NOTIFICATION: orderId=" + e.orderId + ", event=" + e.eventType + ", message=" + e.message);
	}

	public java.util.List<Notification> all() {
		return repository.findAll();
	}
}
