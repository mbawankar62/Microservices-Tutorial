package com.microservice.orderservice.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import com.microservice.orderservice.common.Payment;

//PAYMENT-SERVICE
@FeignClient(name = "payment-service") // must match Eureka service name
public interface PaymentFeignClient {

    @PostMapping("/payment/doPayment")
    Payment doPayment(Payment payment);
    
    //create a proxy for the CourseClient
    //RestTemplate -> build the request
    // URL , GET , NO , List<COURSE>
}