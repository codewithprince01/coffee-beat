package com.coffeebeat.dto;

import com.coffeebeat.model.Order;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for returning order details with table booking information
 * This avoids circular dependencies and provides a clean API response
 */
public class OrderDetailsDTO {

    private String id;
    private String userId;
    private String customerName;
    private List<OrderItemDTO> items;
    private Double totalPrice;
    private String status;
    private String paymentStatus;
    private String assignedChefId;
    private String assignedChefName;
    private String assignedWaiterId;
    private String assignedWaiterName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Table booking information (if exists)
    private TableBookingInfo tableBooking;

    /**
     * Nested class for table booking information
     */
    public static class TableBookingInfo {
        private String bookingId;
        private String tableNumber;
        private LocalDateTime bookingDateTime;
        private Integer peopleCount;
        private String specialRequests;

        public TableBookingInfo() {
        }

        public TableBookingInfo(String bookingId, String tableNumber, LocalDateTime bookingDateTime,
                Integer peopleCount, String specialRequests) {
            this.bookingId = bookingId;
            this.tableNumber = tableNumber;
            this.bookingDateTime = bookingDateTime;
            this.peopleCount = peopleCount;
            this.specialRequests = specialRequests;
        }

        // Getters and Setters
        public String getBookingId() {
            return bookingId;
        }

        public void setBookingId(String bookingId) {
            this.bookingId = bookingId;
        }

        public String getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }

        public LocalDateTime getBookingDateTime() {
            return bookingDateTime;
        }

        public void setBookingDateTime(LocalDateTime bookingDateTime) {
            this.bookingDateTime = bookingDateTime;
        }

        public Integer getPeopleCount() {
            return peopleCount;
        }

        public void setPeopleCount(Integer peopleCount) {
            this.peopleCount = peopleCount;
        }

        public String getSpecialRequests() {
            return specialRequests;
        }

        public void setSpecialRequests(String specialRequests) {
            this.specialRequests = specialRequests;
        }
    }

    /**
     * Nested class for order item information
     */
    public static class OrderItemDTO {
        private String productId;
        private String productName;
        private Double price;
        private Integer quantity;
        private Double subtotal;

        public OrderItemDTO() {
        }

        public OrderItemDTO(String productId, String productName, Double price, Integer quantity) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.quantity = quantity;
            this.subtotal = price * quantity;
        }

        // Getters and Setters
        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Double getPrice() {
            return price;
        }

        public void setPrice(Double price) {
            this.price = price;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Double getSubtotal() {
            return subtotal;
        }

        public void setSubtotal(Double subtotal) {
            this.subtotal = subtotal;
        }
    }

    // Default constructor
    public OrderDetailsDTO() {
    }

    /**
     * Factory method to create OrderDetailsDTO from Order entity
     */
    public static OrderDetailsDTO fromOrder(Order order) {
        OrderDetailsDTO dto = new OrderDetailsDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setCustomerName(order.getCustomerName());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus() != null ? order.getStatus().getStatus() : null);
        dto.setPaymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().getStatus() : null);
        dto.setAssignedChefId(order.getAssignedChefId());
        dto.setAssignedChefName(order.getAssignedChefName());
        dto.setAssignedWaiterId(order.getAssignedWaiterId());
        dto.setAssignedWaiterName(order.getAssignedWaiterName());
        dto.setNotes(order.getNotes());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        // Convert order items
        if (order.getItems() != null) {
            List<OrderItemDTO> itemDTOs = order.getItems().stream()
                    .map(item -> new OrderItemDTO(
                            item.getProductId(),
                            item.getProductName(),
                            item.getPrice(),
                            item.getQuantity()))
                    .collect(Collectors.toList());
            dto.setItems(itemDTOs);
        }

        return dto;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getAssignedChefId() {
        return assignedChefId;
    }

    public void setAssignedChefId(String assignedChefId) {
        this.assignedChefId = assignedChefId;
    }

    public String getAssignedChefName() {
        return assignedChefName;
    }

    public void setAssignedChefName(String assignedChefName) {
        this.assignedChefName = assignedChefName;
    }

    public String getAssignedWaiterId() {
        return assignedWaiterId;
    }

    public void setAssignedWaiterId(String assignedWaiterId) {
        this.assignedWaiterId = assignedWaiterId;
    }

    public String getAssignedWaiterName() {
        return assignedWaiterName;
    }

    public void setAssignedWaiterName(String assignedWaiterName) {
        this.assignedWaiterName = assignedWaiterName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public TableBookingInfo getTableBooking() {
        return tableBooking;
    }

    public void setTableBooking(TableBookingInfo tableBooking) {
        this.tableBooking = tableBooking;
    }
}
