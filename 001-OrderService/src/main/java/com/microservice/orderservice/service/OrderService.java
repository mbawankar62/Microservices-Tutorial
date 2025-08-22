package com.microservice.orderservice.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.orderservice.common.Payment;
import com.microservice.orderservice.common.TransactionRequest;
import com.microservice.orderservice.common.TransactionResponse;
import com.microservice.orderservice.entity.Order;
import com.microservice.orderservice.exception.OrderNotFoundException;
import com.microservice.orderservice.exception.OrderValidationException;
import com.microservice.orderservice.feignclient.PaymentFeignClient;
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
    
    @Autowired
    private PaymentFeignClient paymentFeignClient;

    //below value will fetch from config-cloud-server git
    @Value("${microservice.payment-service.endpoints.endpoint.uri}")
    private String ENDPOINT_URL;

    public static final String ORDER_SERVICE="orderservice";
    
    //@CircuitBreaker(name =ORDER_SERVICE,fallbackMethod = "getAllAvailableProducts")
    //@Retry(name =ORDER_SERVICE,fallbackMethod = "getAllAvailableProducts")
    public TransactionResponse saveOrder_Old(TransactionRequest request) throws Exception {
    	
        String response = "";
        
        /**
         * exception is being thrown — specifically that your InvalidOrderException when name is 
         *  empty , null 
         *  is getting caught by the @CircuitBreaker fallback,
         *  so in postman getting response ,to avoid that keep this validation outside of
         *  @CircuitBreaker
         */
        
        // if (request.getOrder().getName() == null || request.getOrder().getName().isEmpty() || request.getOrder().getName().isBlank()) {
    	//    throw new InvalidOrderException("Order name cannot be null, empty, or blank");
    	//}
        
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
   
    
    public TransactionResponse saveOrder(TransactionRequest request) throws Exception {
        //validate input (OUTSIDE @CircuitBreaker logic)
        validateOrderRequest(request);

        //delegate to a method protected by CircuitBreaker
        return processOrder(request);
    }

    @CircuitBreaker(name = ORDER_SERVICE, fallbackMethod = "getAllAvailableProducts")
    public TransactionResponse processOrder(TransactionRequest request) throws Exception {
        String response = "";
        Order order = request.getOrder();
        Payment payment = request.getPayment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getPrice());

        logger.info("Order-Service Request : {}", new ObjectMapper().writeValueAsString(request));
        //Payment paymentResponse = template.postForObject("http://localhost:9191/payment/doPayment", payment, Payment.class);
        //Payment paymentResponse = template.postForObject("http://PAYMENT-SERVICE/payment/doPayment", payment, Payment.class);
       // Payment paymentResponse = template.postForObject(ENDPOINT_URL, payment, Payment.class);

        /*
        Payment paymentResponse;
        try {
            paymentResponse = webClient.post()
                .uri("/payment/doPayment")
                .bodyValue(payment)
                .retrieve()
                .bodyToMono(Payment.class)
                .block(); // Blocking call, since you're not using reactive stack

            logger.info("WebClient call successful. Payment response: {}", paymentResponse);
        } catch (WebClientResponseException ex) {
            logger.error("WebClient error: {} - {}", ex.getRawStatusCode(), ex.getResponseBodyAsString());
            throw new Exception("Payment service error: " + ex.getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error in WebClient: {}", ex.getMessage());
            throw new Exception("Unexpected error: " + ex.getMessage());
        } */

        Payment paymentResponse = paymentFeignClient.doPayment(payment);
       // Payment paymentResponse = null;
       /* try {
        	 paymentResponse = template.postForObject(ENDPOINT_URL, payment, Payment.class);
        } catch (Exception ex) {
        	 logger.error("Error while calling Payment Service: {}", ex.initCause(ex));
            throw new Exception("Failed to call Payment Service: " + ex.getMessage());
        } */
        response = paymentResponse.getPaymentStatus().equals("success") ?
            "payment processing successful and order placed" :
            "there is a failure in payment api , order added to cart";

        logger.info("Order Service getting Response from Payment-Service : {}", new ObjectMapper().writeValueAsString(response));
        repository.save(order);

        return new TransactionResponse(order, paymentResponse.getAmount(), paymentResponse.getTransactionId(), response);
    }

    private final WebClient webClient = WebClient.builder()
            .baseUrl("http://PAYMENT-SERVICE") // This uses service name from Eureka
            .build();

    
       /**
         *  "status": "INTERNAL_SERVER_ERROR",
    		"errorMessage": "Something went wrong: Order name cannot be null, empty, or blank",
    		"errorCode": "GENERIC_SERVER_ERROR"
    		as I am not handling as GlobalException so it will give this error internal
    		server error
         */
     
    private void validateOrderRequest(TransactionRequest request) {
        if (request == null || request.getOrder() == null) {
            throw new OrderValidationException("Order request cannot be null");
        }

        String name = request.getOrder().getName();
        if (name == null || name.isBlank()) {
            throw new OrderValidationException("Order name cannot be null, empty, or blank");
        }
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

    
    public TransactionResponse getOrder(int orderId) {
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not available with id: " + orderId));
        
        return new TransactionResponse(order, order.getPrice(), "N/A", "Order fetched successfully");
    }

    
}
