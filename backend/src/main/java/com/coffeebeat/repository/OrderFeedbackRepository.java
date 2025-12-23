package com.coffeebeat.repository;

import com.coffeebeat.model.OrderFeedback;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for OrderFeedback entity
 */
@Repository
public interface OrderFeedbackRepository extends MongoRepository<OrderFeedback, String> {

    /**
     * Find feedback by order ID
     */
    Optional<OrderFeedback> findByOrderId(String orderId);

    /**
     * Find all feedback by user ID
     */
    List<OrderFeedback> findByUserId(String userId);

    /**
     * Find feedback by user ID and order ID
     */
    Optional<OrderFeedback> findByUserIdAndOrderId(String userId, String orderId);

    /**
     * Check if feedback exists for an order
     */
    boolean existsByOrderId(String orderId);

    /**
     * Check if feedback exists for a user and order
     */
    boolean existsByUserIdAndOrderId(String userId, String orderId);

    /**
     * Find all feedback with rating >= minRating
     */
    @Query("{ 'rating': { $gte: ?0 } }")
    List<OrderFeedback> findByRatingGreaterThanEqual(Integer minRating);

    /**
     * Find all feedback created after a certain date
     */
    @Query("{ 'createdAt': { $gte: ?0 } }")
    List<OrderFeedback> findByCreatedAtAfter(LocalDateTime dateTime);

    /**
     * Count feedback by rating
     */
    long countByRating(Integer rating);

    /**
     * Delete feedback by order ID
     */
    void deleteByOrderId(String orderId);
}
