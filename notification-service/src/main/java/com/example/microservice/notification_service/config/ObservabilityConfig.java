package com.example.microservice.notification_service.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;

@Configuration
@RequiredArgsConstructor
public class ObservabilityConfig {

    private final KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @PostConstruct
    public void setObservationForKafkaListener() {
        kafkaListenerEndpointRegistry.getListenerContainers()
                .forEach(container -> container.getContainerProperties().setObservationEnabled(true));
    }

    @Bean
    ObservedAspect observedAspect(ObservationRegistry registry) {
        return new ObservedAspect(registry);
    }
}
