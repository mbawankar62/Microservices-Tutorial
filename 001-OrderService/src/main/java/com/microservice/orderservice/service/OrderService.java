package com.microservice.orderservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.orderservice.common.Payment;
import com.microservice.orderservice.common.TransactionRequest;
import com.microservice.orderservice.common.TransactionResponse;
import com.microservice.orderservice.entity.Order;
import com.microservice.orderservice.repository.OrderRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
@RefreshScope
public class OrderService {

    Logger logger= LoggerFactory.getLogger(OrderService.class);
    
    @Autowired
    private OrderRepository repository;
    
    private int attempt = 1;
    
    /*
    public Order saveOrder(Order order) {
    	return repository.save(order);
    }*/
    
    
    @Lazy
    @Autowired
    private RestTemplate template;

    //below value will fetch from config-cloud-server git
    @Value("${microservice.payment-service.endpoints.endpoint.uri}")
    private String ENDPOINT_URL;

    public static final String ORDER_SERVICE="orderservice";
    
    @CircuitBreaker(name =ORDER_SERVICE,fallbackMethod = "getAllAvailableProducts")
    //@Retry(name =ORDER_SERVICE,fallbackMethod = "getAllAvailableProducts")
    public TransactionResponse saveOrder(TransactionRequest request)throws JsonProcessingException {
        String response = "";
        Order order = request.getOrder();
        Payment payment = request.getPayment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getPrice());
        System.out.println("retry method called : "+attempt++);
        //rest call
        logger.info("Order-Service Request : {}" , new ObjectMapper().writeValueAsString(request));
        //Payment paymentResponse = template.postForObject("http://localhost:9191/payment/doPayment", payment, Payment.class);
        //Payment paymentResponse = template.postForObject("http://PAYMENT-SERVICE/payment/doPayment", payment, Payment.class);
        Payment paymentResponse = template.postForObject(ENDPOINT_URL, payment, Payment.class);

        response = paymentResponse.getPaymentStatus().equals("success") ? "payment processing successful and order placed" : "there is a failure in payment api , order added to cart";
        logger.info("Order Service getting Response from Payment-Service : "+new ObjectMapper().writeValueAsString(response));
        repository.save(order);
        return new TransactionResponse(order, paymentResponse.getAmount(), paymentResponse.getTransactionId(), response);
    }
    
    //method will be here getAllAvailableProducts Fallback method
    public TransactionResponse getAllAvailableProducts(TransactionRequest request, Throwable throwable) {
        logger.error("Payment service is down or not responding. Falling back. Reason: {}", throwable.getMessage());

        Order order = request.getOrder();
        Payment payment = request.getPayment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getPrice());

        // Optionally still save the order, depending on business logic
        repository.save(order);

        // Create a fallback response
        return new TransactionResponse(
            order,
            payment.getAmount(),
            "N/A", // No transaction ID due to fallback
            "Payment service is unavailable. Order saved without payment confirmation-resilience4j"
        );
    }

    
}
