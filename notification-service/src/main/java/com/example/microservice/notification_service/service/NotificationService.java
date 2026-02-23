package com.example.microservice.notification_service.service;

import com.example.microservice.order_service.event.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    @KafkaListener(topics = "order-placed", groupId = "notification-service")
    public void handleOrderPlaced(OrderPlacedEvent event) {
        log.info("Received order event for orderNumber={} email={} name={} {}",
                event.getOrderNumber(), event.getEmail(), event.getFirstName(), event.getLastName());

        // Placeholder for actual notification provider integration (email/SMS/push).
        log.info("Notification sent to {} for order {}", event.getEmail(), event.getOrderNumber());
    }
}
