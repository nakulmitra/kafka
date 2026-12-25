package com.devportal.kafka.tutorial.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devportal.kafka.tutorial.entity.Reservation;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
	Optional<Reservation> findByOrderId(Long orderId);
}
