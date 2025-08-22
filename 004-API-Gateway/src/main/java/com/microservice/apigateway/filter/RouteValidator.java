package com.microservice.apigateway.filter;

import java.util.*;
import java.util.function.Predicate;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class RouteValidator {

	//we need to ignore this api from filtering through apigateway
    public static final List<String> openApiEndpoints = List.of(
            "/authController/register",
            "/authController/generateToken",
            "/eureka"
    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> openApiEndpoints
                    .stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));

}
