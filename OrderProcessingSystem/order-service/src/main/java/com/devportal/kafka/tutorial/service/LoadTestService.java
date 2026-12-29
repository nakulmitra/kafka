package com.devportal.kafka.tutorial.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import tools.jackson.databind.JsonNode;

@Service
public class LoadTestService {

	private static final Logger log = LoggerFactory.getLogger(LoadTestService.class);

	private static final int CREATE_THREADS = 9;
	private static final int TOTAL_THREADS = 10;
	private static final long POLL_INTERVAL_MS = 1000;
	private static final long ORDER_TIMEOUT_MS = 120000;

	@Value("${server.port:8080}")
	private int serverPort;

	private final RestTemplate restTemplate = new RestTemplate();

	// Change these IDs to match products available in Inventory Service table.
	private final List<Integer> productIds = Arrays.asList(1, 2, 3);

	public Map<String, Object> executeLoadTest() throws Exception {

		String baseUrl = "http://localhost:" + serverPort;

		String createUrl = baseUrl + "/api/orders";
		String getUrl = baseUrl + "/api/orders/";

		ConcurrentMap<Long, Long> creationTimes = new ConcurrentHashMap<>();

		// Thread-safe collection of order IDs.
		BlockingQueue<Long> orderQueue = new java.util.concurrent.LinkedBlockingQueue<>();

		// Indicates whether all 9 create requests have finished.
		CountDownLatch creationLatch = new CountDownLatch(CREATE_THREADS);

		AtomicInteger successfulCreates = new AtomicInteger();
		AtomicInteger failedCreates = new AtomicInteger();

		AtomicInteger confirmedOrders = new AtomicInteger();
		AtomicInteger cancelledOrders = new AtomicInteger();
		AtomicInteger refundedOrders = new AtomicInteger();
		AtomicInteger timedOutOrders = new AtomicInteger();

		Queue<Long> processingTimes = new ConcurrentLinkedQueue<>();

		ExecutorService executor = Executors.newFixedThreadPool(TOTAL_THREADS);

		long testStartTime = System.currentTimeMillis();

		try {

			// Submit 9 order creation tasks.
			for (int i = 1; i <= CREATE_THREADS; i++) {
				final int taskNumber = i;

				executor.submit(() -> {
					try {
						createOrder(taskNumber, createUrl, orderQueue, creationTimes, successfulCreates, failedCreates);
					} finally {
						creationLatch.countDown();
					}
				});
			}

			// Submit the 10th task for monitoring orders.
			Future<?> monitorFuture = executor.submit(() -> {
				monitorOrders(getUrl, orderQueue, creationTimes, creationLatch, confirmedOrders, cancelledOrders,
						refundedOrders, timedOutOrders, processingTimes);
			});

			// Wait for the monitoring task to finish.
			monitorFuture.get();

		} finally {
			executor.shutdown();
			if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
				executor.shutdownNow();
			}
		}

		long totalTime = System.currentTimeMillis() - testStartTime;

		long averageProcessingTime = processingTimes.isEmpty() ? 0
				: processingTimes.stream().mapToLong(Long::longValue).sum() / processingTimes.size();

		log.info("========== LOAD TEST SUMMARY ==========");
		log.info("Total Create Requests: {}", CREATE_THREADS);
		log.info("Successful Creates: {}", successfulCreates.get());
		log.info("Failed Creates: {}", failedCreates.get());
		log.info("Confirmed Orders: {}", confirmedOrders.get());
		log.info("Cancelled Orders: {}", cancelledOrders.get());
		log.info("Refunded Orders: {}", refundedOrders.get());
		log.info("Timed Out Orders: {}", timedOutOrders.get());
		log.info("Average Order Processing Time: {} ms", averageProcessingTime);
		log.info("Total Load Test Time: {} ms", totalTime);
		log.info("=======================================");

		return Map.of("totalCreateRequests", CREATE_THREADS, "successfulCreates", successfulCreates.get(),
				"failedCreates", failedCreates.get(), "confirmedOrders", confirmedOrders.get(), "cancelledOrders",
				cancelledOrders.get(), "refundedOrders", refundedOrders.get(), "timedOutOrders", timedOutOrders.get(),
				"averageProcessingTimeMs", averageProcessingTime, "totalTestTimeMs", totalTime);
	}

	private void createOrder(int taskNumber, String createUrl, BlockingQueue<Long> orderQueue,
			ConcurrentMap<Long, Long> creationTimes, AtomicInteger successfulCreates, AtomicInteger failedCreates) {
		try {
			Map<String, Object> request = generateRandomRequest();

			long startTime = System.currentTimeMillis();

			log.info("[CREATE-{}] Request: {}", taskNumber, request);

			ResponseEntity<JsonNode> response = restTemplate.postForEntity(createUrl, request, JsonNode.class);

			long responseTime = System.currentTimeMillis() - startTime;
			JsonNode body = response.getBody();

			if (body == null || !body.has("orderId")) {
				throw new IllegalStateException("Create response does not contain orderId: " + body);
			}

			long orderId = body.get("orderId").asLong();
			creationTimes.put(orderId, System.currentTimeMillis());
			orderQueue.put(orderId);

			successfulCreates.incrementAndGet();

			log.info("[CREATE-{}] OrderId: {} | HTTP Status: {} | Response Time: {} ms", taskNumber, orderId,
					response.getStatusCode(), responseTime);

		} catch (Exception e) {
			failedCreates.incrementAndGet();
			log.error("[CREATE-{}] Order creation failed", taskNumber, e);
		}
	}

	private Map<String, Object> generateRandomRequest() {
		int customerId = 100 + (int) (Math.random() * 900);
		
		int productId = productIds.get((int) (Math.random() * productIds.size()));
		
		int quantity = 1 + (int) (Math.random() * 3);

		// Keep amount below the demo payment failure threshold.
		double amount = 500 + (Math.random() * 5000);

		return Map.of("customerId", customerId, "productId", productId, "quantity", quantity, "amount",
				Math.round(amount * 100.0) / 100.0);
	}

	private void monitorOrders(String getUrl, BlockingQueue<Long> orderQueue, ConcurrentMap<Long, Long> creationTimes,
			CountDownLatch creationLatch, AtomicInteger confirmedOrders, AtomicInteger cancelledOrders,
			AtomicInteger refundedOrders, AtomicInteger timedOutOrders, Queue<Long> processingTimes) {

		log.info("[MONITOR] Order monitoring started");

		while (creationLatch.getCount() > 0 || !orderQueue.isEmpty()) {
			try {
				Long orderId = orderQueue.poll(500, TimeUnit.MILLISECONDS);
				if (orderId == null) {
					continue;
				}

				monitorSingleOrder(orderId, getUrl, creationTimes, confirmedOrders, cancelledOrders, refundedOrders,
						timedOutOrders, processingTimes);

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				log.error("[MONITOR] Monitoring interrupted", e);
				return;
			}
		}

		log.info("[MONITOR] All created orders have been monitored");
	}

	private void monitorSingleOrder(Long orderId, String getUrl, ConcurrentMap<Long, Long> creationTimes,
			AtomicInteger confirmedOrders, AtomicInteger cancelledOrders, AtomicInteger refundedOrders,
			AtomicInteger timedOutOrders, Queue<Long> processingTimes) {
		long deadline = System.currentTimeMillis() + ORDER_TIMEOUT_MS;

		log.info("[MONITOR] Monitoring OrderId: {}", orderId);

		while (System.currentTimeMillis() < deadline) {
			try {
				ResponseEntity<JsonNode> response = restTemplate.getForEntity(getUrl + orderId, JsonNode.class);
				JsonNode body = response.getBody();

				if (body == null) {
					Thread.sleep(POLL_INTERVAL_MS);
					continue;
				}

				String status = body.has("status") ? body.get("status").asText()
						: body.has("orderStatus") ? body.get("orderStatus").asText() : "";

				log.info("[MONITOR] OrderId: {} | Current Status: {}", orderId, status);

				if ("CONFIRMED".equalsIgnoreCase(status)) {
					confirmedOrders.incrementAndGet();

					recordProcessingTime(orderId, creationTimes, processingTimes);
					return;
				} else if ("CANCELLED".equalsIgnoreCase(status)) {
					cancelledOrders.incrementAndGet();

					recordProcessingTime(orderId, creationTimes, processingTimes);
					return;
				} else if ("REFUNDED".equalsIgnoreCase(status)) {
					refundedOrders.incrementAndGet();

					recordProcessingTime(orderId, creationTimes, processingTimes);
					return;
				}

				Thread.sleep(POLL_INTERVAL_MS);

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				log.error("[MONITOR] Monitoring interrupted for OrderId: {}", orderId, e);
				return;
			} catch (Exception e) {
				log.error("[MONITOR] Error fetching OrderId: {}", orderId, e);
				try {
					Thread.sleep(POLL_INTERVAL_MS);
				} catch (InterruptedException interruptedException) {
					Thread.currentThread().interrupt();
					return;
				}
			}
		}

		timedOutOrders.incrementAndGet();

		log.warn("[MONITOR] OrderId: {} did not reach a terminal status within {} ms", orderId, ORDER_TIMEOUT_MS);
	}

	private void recordProcessingTime(Long orderId, ConcurrentMap<Long, Long> creationTimes,
			Queue<Long> processingTimes) {
		long createdAt = creationTimes.getOrDefault(orderId, System.currentTimeMillis());
		long processingTime = System.currentTimeMillis() - createdAt;

		processingTimes.add(processingTime);
		log.info("[MONITOR] OrderId: {} reached terminal status in {} ms", orderId, processingTime);
	}

}
