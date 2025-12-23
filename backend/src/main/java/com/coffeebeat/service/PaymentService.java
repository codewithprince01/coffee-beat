package com.coffeebeat.service;

import com.coffeebeat.model.Order;
import com.coffeebeat.repository.OrderRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SignatureException;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private RazorpayClient razorpayClient;

    @Autowired
    private OrderRepository orderRepository;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    /**
     * Create a Razorpay Order
     */
    @Transactional
    public String createPaymentOrder(String orderId) throws Exception {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        if (order.getPaymentStatus() == Order.PaymentStatus.PAID) {
            throw new IllegalStateException("Order is already paid");
        }

        try {
            JSONObject orderRequest = new JSONObject();
            // Amount in paise (1 INR = 100 paise)
            orderRequest.put("amount", (int) (order.getTotalPrice() * 100));
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_" + orderId);
            orderRequest.put("payment_capture", 1); // Auto capture

            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
            String razorpayOrderId = razorpayOrder.get("id");

            // Save Razorpay Order ID to database
            order.setRazorpayOrderId(razorpayOrderId);
            orderRepository.save(order);

            logger.info("Razorpay order created: {} for Order ID: {}", razorpayOrderId, orderId);
            return razorpayOrderId;

        } catch (RazorpayException e) {
            logger.error("Error creating Razorpay order", e);
            throw new RuntimeException("Failed to create payment order", e);
        }
    }

    /**
     * Verify Payment Signature
     */
    @Transactional
    public boolean verifyPayment(String orderId, String razorpayOrderId, String razorpayPaymentId, String signature) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new IllegalArgumentException("Order not found"));

            // Verify signature
            String generatedSignature = calculateRFC2104HMAC(razorpayOrderId + "|" + razorpayPaymentId, razorpaySecret);

            if (generatedSignature.equals(signature)) {
                // Update Order Status
                order.setRazorpayOrderId(razorpayOrderId); // Ensure it's set
                order.setRazorpayPaymentId(razorpayPaymentId);
                order.setRazorpaySignature(signature);
                order.setPaymentStatus(Order.PaymentStatus.PAID);
                order.setStatus(Order.OrderStatus.CONFIRMED); // Automatically confirm paid orders

                orderRepository.save(order);
                logger.info("Payment verified and order updated for Order ID: {}", orderId);
                return true;
            } else {
                logger.error("Payment signature verification failed for Order ID: {}", orderId);
                return false;
            }

        } catch (Exception e) {
            logger.error("Error verifying payment", e);
            return false;
        }
    }

    private String calculateRFC2104HMAC(String data, String secret) throws java.security.SignatureException {
        try {
            SecretKeySpec signingKey = new SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return bytesToHex(rawHmac);
        } catch (Exception e) {
            throw new SignatureException("Failed to generate HMAC : " + e.getMessage(), e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
