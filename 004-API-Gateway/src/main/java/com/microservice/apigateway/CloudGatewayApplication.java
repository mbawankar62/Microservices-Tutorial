package com.microservice.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
public class CloudGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(CloudGatewayApplication.class, args);
	}
	//added for jwt logic,authfilter
	/*@Bean
	public RestTemplate template() {
		return new RestTemplate();
	}*/
}

/*
 * Netflix has discontinued Hystrix, and Spring Cloud is moving to Resilience4j.
 * If this is a new project or you're not required to use Hystrix, I strongly
 * recommend switching to Resilience4j, which is actively maintained and easier
 * to use with Spring Boot 2.3+ and Spring Cloud 2020+.
 */
