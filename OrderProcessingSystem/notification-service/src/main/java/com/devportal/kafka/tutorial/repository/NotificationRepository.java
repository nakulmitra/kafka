package com.devportal.kafka.tutorial.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devportal.kafka.tutorial.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
