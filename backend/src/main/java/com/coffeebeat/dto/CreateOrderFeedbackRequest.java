package com.coffeebeat.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating order feedback
 */
public class CreateOrderFeedbackRequest {

    @NotNull(message = "Order ID is required")
    private String orderId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Size(max = 1000, message = "Feedback text must be less than 1000 characters")
    private String feedbackText;

    // Default constructor
    public CreateOrderFeedbackRequest() {
    }

    // Constructor with fields
    public CreateOrderFeedbackRequest(String orderId, Integer rating, String feedbackText) {
        this.orderId = orderId;
        this.rating = rating;
        this.feedbackText = feedbackText;
    }

    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    @Override
    public String toString() {
        return "CreateOrderFeedbackRequest{" +
                "orderId='" + orderId + '\'' +
                ", rating=" + rating +
                ", feedbackText='" + feedbackText + '\'' +
                '}';
    }
}
