package com.microservice.jwttoken.controller;

import com.microservice.jwttoken.entity.AuthRequest;
import com.microservice.jwttoken.entity.UserCredential;
import com.microservice.jwttoken.service.AuthService;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authController")
public class AuthController {
	
    @Autowired
    private AuthService service;

    //below dependency will allow to create token who are in database
    //need to create this bean in config class
    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public String addNewUser(@RequestBody UserCredential user) {
        return service.saveUser(user);
    }
    
    @PostMapping("/generateToken")
    public String getToken(@RequestBody AuthRequest authRequest) {
    	
    	//below dependency will allow to create token who are in database
    	//with correct credentials
    	//below code will not help to authenticate so need to create our custom
    	//class which will connect with db(i.e.UserDetailsService) see in AuthConfig.class
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword()));
       
        if (authenticate.isAuthenticated()) {
            return service.generateToken(authRequest.getUsername());
        } else {
            throw new RuntimeException("invalid access");
        }
    }

    @GetMapping("/validate")
    public String validateToken(@RequestParam("token") String token) {
        service.validateToken(token);
        return "Token is valid";
    }
}
