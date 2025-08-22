package com.microservice.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class OrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}

	/*After adding @LoadBalanced, 
	 * Spring will intercept calls to http://PAYMENT-SERVICE and resolve the actual instance(s) via Eureka.
	 * Error was coming:: java.net.UnknownHostException: PAYMENT-SERVICE
	 *
	 */
	
	 @Bean
	 @LoadBalanced //This is what enables Eureka + Ribbon/LoadBalancer support
	public RestTemplate restTemplate(){
		return new RestTemplate();
	}
}
