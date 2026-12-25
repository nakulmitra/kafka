package com.devportal.kafka.tutorial.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devportal.kafka.tutorial.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

}
