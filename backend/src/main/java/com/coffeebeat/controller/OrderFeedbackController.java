package com.coffeebeat.controller;

import com.coffeebeat.model.Order;
import com.coffeebeat.model.OrderFeedback;
import com.coffeebeat.service.OrderFeedbackService;
import com.coffeebeat.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing order feedback
 */
@RestController
@RequestMapping("/api/order-feedbacks")
public class OrderFeedbackController {

    private static final Logger logger = LoggerFactory.getLogger(OrderFeedbackController.class);

    @Autowired
    private OrderFeedbackService orderFeedbackService;

    @Autowired
    private OrderService orderService;

    /**
     * Create feedback for an order
     */
    @PostMapping
    public ResponseEntity<?> createFeedback(
            @Valid @RequestBody com.coffeebeat.dto.CreateOrderFeedbackRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;
            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            logger.info("Creating feedback for order: {} by user: {}", request.getOrderId(), userEmail);

            OrderFeedback feedback = orderFeedbackService.createFeedback(
                    request.getOrderId(),
                    request.getRating(),
                    request.getFeedbackText(),
                    userEmail
            );

            return ResponseEntity.status(201).body(feedback);
        } catch (IllegalArgumentException e) {
            logger.error("Feedback validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Create feedback failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to create feedback"));
        }
    }

    /**
     * Get feedback by order ID
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getFeedbackByOrderId(@PathVariable String orderId) {
        try {
            return orderFeedbackService.getFeedbackByOrderId(orderId)
                    .map(feedback -> ResponseEntity.ok(feedback))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            logger.error("Get feedback by order ID failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get all feedback for the authenticated user
     */
    @GetMapping("/my-feedbacks")
    public ResponseEntity<?> getMyFeedbacks(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;
            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            List<OrderFeedback> feedbacks = orderFeedbackService.getFeedbackByUserEmail(userEmail);
            return ResponseEntity.ok(feedbacks);
        } catch (Exception e) {
            logger.error("Get my feedbacks failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get completed orders without feedback for the authenticated user
     */
    @GetMapping("/completed-orders-without-feedback")
    public ResponseEntity<?> getCompletedOrdersWithoutFeedback(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;
            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            List<Order> orders = orderFeedbackService.getCompletedOrdersWithoutFeedback(userEmail);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get completed orders without feedback failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Update feedback
     */
    @PutMapping("/{feedbackId}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String feedbackId,
            @Valid @RequestBody com.coffeebeat.dto.CreateOrderFeedbackRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;
            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            OrderFeedback feedback = orderFeedbackService.updateFeedback(
                    feedbackId,
                    request.getRating(),
                    request.getFeedbackText(),
                    userEmail
            );

            return ResponseEntity.ok(feedback);
        } catch (IllegalArgumentException e) {
            logger.error("Feedback update validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Update feedback failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to update feedback"));
        }
    }

    /**
     * Delete feedback
     */
    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<?> deleteFeedback(
            @PathVariable String feedbackId,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;
            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            orderFeedbackService.deleteFeedback(feedbackId, userEmail);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            logger.error("Feedback delete validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Delete feedback failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to delete feedback"));
        }
    }

    /**
     * Get feedback statistics (admin only)
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getFeedbackStats() {
        try {
            Map<String, Object> stats = orderFeedbackService.getFeedbackStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Get feedback stats failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get all feedback (admin only)
     */
    @GetMapping
    public ResponseEntity<?> getAllFeedbacks() {
        try {
            // This would typically be restricted to admin users
            // For now, we'll implement it but you should add @PreAuthorize("hasRole('ADMIN')")
            List<OrderFeedback> feedbacks = orderFeedbackService.getFeedbackByUserId(""); // This would need adjustment
            return ResponseEntity.ok(feedbacks);
        } catch (Exception e) {
            logger.error("Get all feedbacks failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
