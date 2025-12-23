package com.coffeebeat.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayConfig {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        // Validation moved to service usage or allowed to fail if keys are missing
        // For development/mocking, we can check basic validity
        if (keyId == null || keySecret == null) {
            // Providing a fallback or letting it throw depending on strictness
            // For now, we assume they are provided or will fail at runtime clearly
        }
        return new RazorpayClient(keyId, keySecret);
    }
}
