package com.microservice.orderservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.microservice.orderservice.common.TransactionRequest;
import com.microservice.orderservice.common.TransactionResponse;
import com.microservice.orderservice.entity.Order;
import com.microservice.orderservice.service.OrderService;
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService service;
    
    //@RequestHeader("loggedInUserName")String userName to extract username from jwttoken
    @PostMapping("/bookOrder")
    public TransactionResponse bookOrder(@RequestBody TransactionRequest request, 
    	@RequestHeader("loggedInUserName")String userName) throws JsonProcessingException {
        return service.saveOrder(request);
        //I want to add orderId in payment table,
        //so do rest call to payment api an pass order id
    }
    
    /*@PostMapping("/bookOrder")
    public TransactionResponse bookOrder(@RequestBody TransactionRequest request) {
        return service.saveOrder(request);
    }*/
}
