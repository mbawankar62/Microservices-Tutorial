package com.microservice.jwttoken.service;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.microservice.jwttoken.Exception.UserAlreadyExistsException;
import com.microservice.jwttoken.entity.UserCredential;
import com.microservice.jwttoken.repository.UserCredentialRepository;

@Service
public class AuthService {
	
	//1
    @Autowired
    private UserCredentialRepository repository;
    
    //we need to create bean in config then only autowired here
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    //2
    public String saveUser_(UserCredential credential) {
        credential.setPassword(passwordEncoder.encode(credential.getPassword()));
        repository.save(credential);// we can not save string password so creating AuthConfig
        return "user added to the system";
    }

    public String saveUser(UserCredential credential) {
        Optional<UserCredential> existing = repository.findByName(credential.getName());
        if (existing.isPresent()) {
            throw new UserAlreadyExistsException("Username already exists");
        }
        credential.setPassword(passwordEncoder.encode(credential.getPassword()));
        repository.save(credential);
        return "User added successfully";
    }
    public String generateToken(String username) {
        return jwtService.generateToken(username);
    }

    public void validateToken(String token) {
        jwtService.validateToken(token);
    }


}
