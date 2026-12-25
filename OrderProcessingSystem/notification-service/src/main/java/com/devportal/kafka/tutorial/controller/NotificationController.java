package com.devportal.kafka.tutorial.controller;

import org.springframework.web.bind.annotation.*;

import com.devportal.kafka.tutorial.entity.Notification;
import com.devportal.kafka.tutorial.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
	private final NotificationService service;

	public NotificationController(NotificationService s) {
		service = s;
	}

	@GetMapping
	public List<Notification> all() {
		return service.all();
	}
}
