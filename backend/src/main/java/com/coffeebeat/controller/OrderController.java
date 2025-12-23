package com.coffeebeat.controller;

import com.coffeebeat.model.Order;
import com.coffeebeat.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    /**
     * Create a new order
     */
    /**
     * Create a new order
     */
    @PostMapping
    public ResponseEntity<?> createOrder(
            @jakarta.validation.Valid @RequestBody com.coffeebeat.dto.CreateOrderRequest orderRequest,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            logger.info("Received order creation request for user: {}",
                    userDetails != null ? userDetails.getUsername() : "anonymous");

            String userId = "anonymous";
            if (userDetails != null) {
                userId = userDetails.getUsername();
            }

            Order createdOrder = orderService.createOrderFromDto(orderRequest, userId);
            logger.info("Order created successfully with ID: {}", createdOrder.getId());
            return ResponseEntity.status(201).body(createdOrder);
        } catch (IllegalArgumentException e) {
            logger.error("Order validation failed: {}", e.getMessage());
            // Return 409 Conflict for stock issues and validation errors
            if (e.getMessage().contains("Insufficient stock") || e.getMessage().contains("Out of stock") ||
                    e.getMessage().contains("Product not found") || e.getMessage().contains("inactive")) {
                return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            logger.error("Order processing failed: {}", e.getMessage(), e);
            // Handle stock and product related runtime errors
            String msg = e.getMessage();
            if (msg != null && (msg.contains("stock") || msg.contains("product") || msg.contains("Product"))) {
                return ResponseEntity.status(409).body(Map.of("error", msg));
            }
            return ResponseEntity.badRequest().body(Map.of("error", msg != null ? msg : "Order processing failed"));
        } catch (Exception e) {
            logger.error("Create order failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to create order: " + e.getMessage()));
        }
    }

    /**
     * Get order by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        try {
            Order order = orderService.getOrderById(id);
            if (order == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            logger.error("Get order failed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get all orders (admin only)
     */
    @GetMapping
    public ResponseEntity<?> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Order> orders = orderService.findAll(pageable);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get all orders failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get my orders (for authenticated customer)
     * Returns orders with table booking information
     */
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : null;

            if (userEmail == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
            }

            // Get orders with table booking information
            List<com.coffeebeat.dto.OrderDetailsDTO> orders = orderService.getUserOrdersWithTableInfo(userEmail);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get my orders failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get order statistics (admin)
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getOrderStats() {
        try {
            Map<String, Object> stats = orderService.getOrderStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Get order stats failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get today's orders (admin)
     */
    @GetMapping("/today")
    public ResponseEntity<List<Order>> getTodayOrders() {
        try {
            List<Order> orders = orderService.getTodayOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get today orders failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get chef orders (for chef dashboard)
     */
    @GetMapping("/chef-orders")
    public ResponseEntity<List<Order>> getChefOrders(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).build();
            }
            List<Order> orders = orderService.getOrdersForChef(userDetails.getUsername());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get chef orders failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get waiter orders (for waiter dashboard)
     */
    @GetMapping("/waiter-orders")
    public ResponseEntity<List<Order>> getWaiterOrders(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).build();
            }
            List<Order> orders = orderService.getOrdersForWaiter(userDetails.getUsername());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get waiter orders failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get orders needing chef attention
     */
    @GetMapping("/needing-chef")
    public ResponseEntity<List<Order>> getOrdersNeedingChef() {
        try {
            List<Order> orders = orderService.getOrdersNeedingChef();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get orders needing chef failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get orders needing waiter attention
     */
    @GetMapping("/needing-waiter")
    public ResponseEntity<List<Order>> getOrdersNeedingWaiter() {
        try {
            List<Order> orders = orderService.getOrdersNeedingWaiter();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Get orders needing waiter failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update order status
     */
    /**
     * Update order status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable String id,
            @jakarta.validation.Valid @RequestBody com.coffeebeat.dto.UpdateOrderStatusRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : "admin@coffee.test";

            Order.OrderStatus orderStatus;
            try {
                orderStatus = Order.OrderStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.error("Invalid status: {}", request.getStatus());
                return ResponseEntity.badRequest().build();
            }

            Order updatedOrder = orderService.updateOrderStatus(
                    id,
                    orderStatus,
                    request.getChefId(),
                    request.getWaiterId(),
                    userEmail);

            return ResponseEntity.ok(updatedOrder);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid status update: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Update order status failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Cancel order
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : "admin@coffee.test";
            Order cancelledOrder = orderService.cancelOrder(id, userEmail);
            return ResponseEntity.ok(cancelledOrder);
        } catch (Exception e) {
            logger.error("Cancel order failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Assign order to chef
     */
    @PutMapping("/{id}/assign-chef")
    public ResponseEntity<Order> assignOrderToChef(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        try {
            String chefId = body.get("chefId");
            if (chefId == null || chefId.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Order assignedOrder = orderService.assignOrderToChef(id, chefId);
            return ResponseEntity.ok(assignedOrder);
        } catch (Exception e) {
            logger.error("Assign order to chef failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Assign order to waiter
     */
    @PutMapping("/{id}/assign-waiter")
    public ResponseEntity<Order> assignOrderToWaiter(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        try {
            String waiterId = body.get("waiterId");
            if (waiterId == null || waiterId.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Order assignedOrder = orderService.assignOrderToWaiter(id, waiterId);
            return ResponseEntity.ok(assignedOrder);
        } catch (Exception e) {
            logger.error("Assign order to waiter failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get order by ID with table information
     * Returns OrderDetailsDTO with table booking information if available
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<?> getOrderDetailsWithTableInfo(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String userEmail = userDetails != null ? userDetails.getUsername() : "admin@coffee.test";
            com.coffeebeat.dto.OrderDetailsDTO orderDetails = orderService.getOrderDetailsDTO(id, userEmail);
            return ResponseEntity.ok(orderDetails);
        } catch (IllegalArgumentException e) {
            logger.error("Get order details failed: {}", e.getMessage());
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Get order details failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to fetch order details"));
        }
    }

    /**
     * Link order with table booking
     */
    @PutMapping("/{id}/link-table")
    public ResponseEntity<?> linkOrderWithTableBooking(
            @PathVariable String id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            String tableBookingId = body.get("tableBookingId");
            if (tableBookingId == null || tableBookingId.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Table booking ID is required"));
            }

            Order linkedOrder = orderService.linkOrderWithTableBooking(id, tableBookingId);
            return ResponseEntity.ok(linkedOrder);
        } catch (IllegalArgumentException e) {
            logger.error("Link order with table booking failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Link order with table booking failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to link order with table booking"));
        }
    }

    /**
     * Test order creation endpoint
     */
    @PostMapping("/test")
    public ResponseEntity<String> testOrderCreation() {
        try {
            Order testOrder = new Order();
            testOrder.setUserId("test-user");
            testOrder.setTotalPrice(10.0);
            testOrder.setNotes("Test order");

            Order.OrderItem item = new Order.OrderItem("test-product", "Test Product", 5.0, 2);
            testOrder.setItems(List.of(item));

            Order savedOrder = orderService.createOrder(testOrder, "test-user");
            logger.info("Test order created with ID: {}", savedOrder.getId());
            return ResponseEntity.ok("Test order created with ID: " + savedOrder.getId());
        } catch (Exception e) {
            logger.error("Test order creation failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("Test failed: " + e.getMessage());
        }
    }
}
