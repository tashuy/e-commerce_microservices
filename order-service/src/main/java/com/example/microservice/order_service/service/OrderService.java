package com.example.microservice.order_service.service;

import com.example.microservice.order_service.client.InventoryClient;
import com.example.microservice.order_service.dto.OrderRequest;
import com.example.microservice.order_service.event.OrderPlacedEvent;
import com.example.microservice.order_service.model.Order;
import com.example.microservice.order_service.repo.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    public void placeOrder(OrderRequest orderRequest) {

        boolean isProductInStock =
                inventoryClient.isInStock(orderRequest.skuCode(), orderRequest.quantity());

        if (isProductInStock) {

            Order order = new Order();
            order.setOrderNumber(UUID.randomUUID().toString());
            order.setSkuCode(orderRequest.skuCode());
            order.setQuantity(orderRequest.quantity());
            order.setPrice(
                    orderRequest.price()
                            .multiply(BigDecimal.valueOf(orderRequest.quantity()))
            );

            orderRepository.save(order);

            OrderPlacedEvent orderServiceEvent = new OrderPlacedEvent();
            orderServiceEvent.setOrderNumber(order.getOrderNumber());
            orderServiceEvent.setEmail(orderRequest.userDetails().email());
            orderServiceEvent.setFirstName(orderRequest.userDetails().firstName());
            orderServiceEvent.setLastName(orderRequest.userDetails().lastName());
            log.info("UserDetails: {}", orderRequest.userDetails());


            //send the msg to kafka templates ---> notification srvice and the field u required is (orderno,email)
            log.info("Start - Sending OrderServiceEvent {} to Kafka topic order-placed", orderServiceEvent);
            kafkaTemplate.send("order-placed", orderServiceEvent);
            log.info("End - Sending OrderServiceEvent {} to Kafka topic order-placed", orderServiceEvent);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product with SkuCode " + orderRequest.skuCode() + " is not in stock"
            );
        }
    }
}
