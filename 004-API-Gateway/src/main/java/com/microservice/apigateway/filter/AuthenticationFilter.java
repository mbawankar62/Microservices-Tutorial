package com.microservice.apigateway.filter;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
//import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.http.server.reactive.ServerHttpResponse;
import reactor.core.publisher.Mono;
import org.springframework.http.MediaType;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
/**
 * token we don't want to do validate manually which we are creating in jwt
 * security, so we are giving that responsibility to gateway
 */
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

	@Autowired
	private RouteValidator validator;

	// @Autowired
	// private RestTemplate template;

	@Autowired
	private JwtUtil jwtUtil;

	public AuthenticationFilter() {
		super(Config.class);
	}

	//below code we written for jwt validation through gateway
	@Override // webflux dependency required
	public GatewayFilter apply(Config config) {
		return ((exchange, chain) -> {
			
			ServerHttpRequest request = null;
			
			if (validator.isSecured.test(exchange.getRequest())) {
				// header contains token or not
				//if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
					//throw new RuntimeException("missing authorization header");
				//}
				
				 if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
			            return handleError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
			        }
				 
				if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
				    ServerHttpResponse response = exchange.getResponse();
				    response.setStatusCode(HttpStatus.UNAUTHORIZED);
				    response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");

				    String body = "{\"error\": \"Authorization token is required\"}";
				    DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));

				    return response.writeWith(Mono.just(buffer));
				}


				String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
				if (authHeader != null && authHeader.startsWith("Bearer ")) {
					authHeader = authHeader.substring(7);
				}
				try {
                    //REST call to AUTH service
					//below code again we are calling other service api call , security issue so use jwtUtil.validateToken(authHeader)
                    //template.getForObject("http://IDENTITY-SERVICE//validate?token" + authHeader, String.class);
					jwtUtil.validateToken(authHeader);
					
					/**
					 * Now lets consider we are validating api through jwt token
					 * via api gateway , but out payment and order service not aware about
					 * userdetails so in that case we will extract that data in each microservice
					 * so below logic is doing that
					 * to extract user name ,extracting logic written in jwtUtil.java
					 */
					request = exchange.getRequest()
								.mutate()
								.header("loggedInUserName", jwtUtil.extractUsername(authHeader))
								.build();
				} catch (Exception e) {
					System.out.println("invalid access...!");
					throw new RuntimeException("un authorized access to application");
				}
			}
			//return chain.filter(exchange);
			return chain.filter(exchange.mutate().request(request).build());
		});
	}

	public static class Config {

	}
	
	private Mono<Void> handleError(ServerWebExchange exchange, String errorMessage, HttpStatus status) {
	        ServerHttpResponse response = exchange.getResponse();
	        response.setStatusCode(status);
	        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

	        String body = String.format("{ \"error\": \"%s\" }", errorMessage);
	        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

	        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
	    }
}
