package com.coffeebeat.scheduler;

import com.coffeebeat.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scheduled job to clean up past bookings
 */
@Component
public class SlotCleanupJob {

    private static final Logger logger = LoggerFactory.getLogger(SlotCleanupJob.class);

    @Autowired
    private BookingService bookingService;

    /**
     * Run every 15 minutes to mark past bookings as COMPLETED
     */
    @Scheduled(cron = "0 0/15 * * * *")
    public void autoCompletePastBookings() {
        logger.info("Starting scheduled slot cleanup job");
        try {
            bookingService.autoCompletePastBookings();
            logger.info("Slot cleanup job completed successfully");
        } catch (Exception e) {
            logger.error("Slot cleanup job failed: {}", e.getMessage(), e);
        }
    }
}
