package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.service.OrderService;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/")
public class OrderController {


    private final OrderService orderService;
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    //convert this after such it picks userId from JWT token
    @GetMapping("/orders/{userId}")
    public ResponseEntity<Page<OrderDTO>> getUserOrders(
            @PathVariable String userId,
            @RequestParam(required = false)  String status,
            @RequestParam(required = false)  LocalDate startDate,
            @RequestParam(required = false)  LocalDate endDate,
            @RequestParam(required = false)  Integer page,
            @RequestParam(required = false)  Integer size) {

        Page<OrderDTO> orders = orderService.getUserOrders(
                userId, status, startDate, endDate, page, size
        );

        return ResponseEntity.ok().body(orders);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable  String orderId) {
        OrderDTO order = orderService.getOrderById(orderId);
        return ResponseEntity.ok().body(order);
    }

    @GetMapping("/allOrders")
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseEntity.ok().body(orders);
    }

}

