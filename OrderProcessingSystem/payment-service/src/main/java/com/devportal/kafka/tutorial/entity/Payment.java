package com.devportal.kafka.tutorial.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "payments", schema = "tutorial", uniqueConstraints = @UniqueConstraint(columnNames = "orderId"))
public class Payment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true)
	private Long orderId;
	private Double amount;
	private String paymentStatus;
	private String transactionReference;
	private LocalDateTime createdAt;

	@PrePersist
	public void prePersist() {
		createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long v) {
		orderId = v;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAmount(Double v) {
		amount = v;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String v) {
		paymentStatus = v;
	}

	public String getTransactionReference() {
		return transactionReference;
	}

	public void setTransactionReference(String v) {
		transactionReference = v;
	}
}
