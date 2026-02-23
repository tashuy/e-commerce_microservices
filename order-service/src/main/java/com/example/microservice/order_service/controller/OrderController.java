package com.example.microservice.order_service.controller;

import com.example.microservice.order_service.dto.OrderRequest;
import com.example.microservice.order_service.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String placeOrder(@Valid @RequestBody OrderRequest orderRequest) {

        log.info("Received Order Request for skuCode: {}", orderRequest.skuCode());

        orderService.placeOrder(orderRequest);

        return "Order placed successfully";
    }
}
