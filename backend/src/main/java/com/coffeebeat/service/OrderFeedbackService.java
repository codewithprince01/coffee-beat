package com.coffeebeat.service;

import com.coffeebeat.model.Order;
import com.coffeebeat.model.OrderFeedback;
import com.coffeebeat.model.User;
import com.coffeebeat.repository.OrderFeedbackRepository;
import com.coffeebeat.repository.OrderRepository;
import com.coffeebeat.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing order feedbacks
 */
@Service
public class OrderFeedbackService {

    private static final Logger logger = LoggerFactory.getLogger(OrderFeedbackService.class);

    @Autowired
    private OrderFeedbackRepository orderFeedbackRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create feedback for an order
     */
    public OrderFeedback createFeedback(String orderId, Integer rating, String feedbackText, String userEmail) {
        logger.info("Creating feedback for order: {} by user: {}", orderId, userEmail);

        // Validate user exists
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        // Validate order exists and belongs to user
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        // Check if order belongs to the user (order.getUserId() can be email or ID)
        boolean orderBelongsToUser = order.getUserId().equals(userEmail) || order.getUserId().equals(user.getId());
        if (!orderBelongsToUser) {
            throw new IllegalArgumentException("Order does not belong to this user");
        }

        // Check if order is completed or served (both should allow feedback)
        if (order.getStatus() != Order.OrderStatus.COMPLETED && order.getStatus() != Order.OrderStatus.SERVED) {
            logger.warn("Order status not eligible for feedback: {}", order.getStatus());
            throw new IllegalArgumentException("Feedback can only be given for completed or served orders");
        }

        // Check if feedback already exists for this order
        if (orderFeedbackRepository.existsByOrderId(orderId)) {
            throw new IllegalArgumentException("Feedback already exists for this order");
        }

        // Create and save feedback
        OrderFeedback feedback = new OrderFeedback();
        feedback.setUserId(user.getId());
        feedback.setOrderId(orderId);
        feedback.setRating(rating);
        feedback.setFeedbackText(feedbackText);

        OrderFeedback savedFeedback = orderFeedbackRepository.save(feedback);
        logger.info("Feedback created successfully with ID: {}", savedFeedback.getId());

        return savedFeedback;
    }

    /**
     * Get feedback by order ID
     */
    public Optional<OrderFeedback> getFeedbackByOrderId(String orderId) {
        return orderFeedbackRepository.findByOrderId(orderId);
    }

    /**
     * Get all feedback by user ID
     */
    public List<OrderFeedback> getFeedbackByUserId(String userId) {
        return orderFeedbackRepository.findByUserId(userId);
    }

    /**
     * Get feedback by user email
     */
    public List<OrderFeedback> getFeedbackByUserEmail(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));
        return orderFeedbackRepository.findByUserId(user.getId());
    }

    /**
     * Get all feedback for completed orders of a user
     */
    public List<OrderFeedback> getCompletedOrderFeedbacksForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        // Get all completed orders for the user
        List<Order> completedOrders = orderRepository.findByUserIdAndStatus(userEmail, Order.OrderStatus.COMPLETED);

        // Get feedback for these orders
        return completedOrders.stream()
                .map(order -> orderFeedbackRepository.findByOrderId(order.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    /**
     * Get completed orders without feedback for a user
     */
    public List<Order> getCompletedOrdersWithoutFeedback(String userEmail) {
        logger.info("🔍 Fetching completed orders without feedback for user: {}", userEmail);

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        logger.info("✅ User found - ID: {}, Email: {}", user.getId(), user.getEmail());

        // Get all completed/served orders for the user
        List<Order.OrderStatus> eligibleStatuses = List.of(Order.OrderStatus.COMPLETED, Order.OrderStatus.SERVED);

        List<Order> completedOrders = orderRepository.findByUserIdAndStatusIn(userEmail, eligibleStatuses);
        logger.info("📊 Found {} COMPLETED/SERVED orders for userId: {}", completedOrders.size(), userEmail);

        // Also try with user.getId()
        List<Order> completedOrdersById = orderRepository.findByUserIdAndStatusIn(user.getId(), eligibleStatuses);
        logger.info("📊 Found {} COMPLETED/SERVED orders for user.getId(): {}", completedOrdersById.size(),
                user.getId());

        // Use whichever has results
        if (completedOrders.isEmpty() && !completedOrdersById.isEmpty()) {
            logger.info("⚠️ Using user.getId() instead of email for query");
            completedOrders = completedOrdersById;
        }

        // Filter orders that don't have feedback yet
        List<Order> ordersWithoutFeedback = completedOrders.stream()
                .filter(order -> {
                    boolean hasFeedback = orderFeedbackRepository.existsByOrderId(order.getId());
                    logger.debug("Order {} - Has feedback: {}", order.getId(), hasFeedback);
                    return !hasFeedback;
                })
                .toList();

        logger.info("✅ Returning {} orders without feedback", ordersWithoutFeedback.size());
        return ordersWithoutFeedback;
    }

    /**
     * Update feedback
     */
    public OrderFeedback updateFeedback(String feedbackId, Integer rating, String feedbackText, String userEmail) {
        OrderFeedback feedback = orderFeedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found: " + feedbackId));

        // Verify ownership
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        if (!feedback.getUserId().equals(user.getId())) {
            throw new IllegalArgumentException("Feedback does not belong to this user");
        }

        // Update feedback
        feedback.setRating(rating);
        feedback.setFeedbackText(feedbackText);
        feedback.preUpdate();

        return orderFeedbackRepository.save(feedback);
    }

    /**
     * Delete feedback
     */
    public void deleteFeedback(String feedbackId, String userEmail) {
        OrderFeedback feedback = orderFeedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new IllegalArgumentException("Feedback not found: " + feedbackId));

        // Verify ownership
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userEmail));

        if (!feedback.getUserId().equals(user.getId())) {
            throw new IllegalArgumentException("Feedback does not belong to this user");
        }

        orderFeedbackRepository.delete(feedback);
        logger.info("Feedback deleted: {}", feedbackId);
    }

    /**
     * Get feedback statistics
     */
    public java.util.Map<String, Object> getFeedbackStats() {
        List<OrderFeedback> allFeedbacks = orderFeedbackRepository.findAll();

        if (allFeedbacks.isEmpty()) {
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("totalFeedbacks", 0);
            stats.put("averageRating", 0.0);
            stats.put("ratingDistribution", new java.util.HashMap<>());
            return stats;
        }

        double averageRating = allFeedbacks.stream()
                .mapToInt(OrderFeedback::getRating)
                .average()
                .orElse(0.0);

        java.util.Map<Integer, Long> ratingDistribution = allFeedbacks.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        OrderFeedback::getRating,
                        java.util.stream.Collectors.counting()));

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalFeedbacks", allFeedbacks.size());
        stats.put("averageRating", Math.round(averageRating * 100.0) / 100.0);
        stats.put("ratingDistribution", ratingDistribution);

        return stats;
    }
}
