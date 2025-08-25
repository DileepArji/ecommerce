package com.ecommerce.order_command_service.controller;

import com.ecommerce.order_command_service.service.OrderCommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/")
public class OrderCommandController {

    private final OrderCommandService orderCommandService;
    @Autowired
    public OrderCommandController(OrderCommandService orderService) {
        this.orderCommandService = orderService;
    }



}

