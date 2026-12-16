package com.uday.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uday.ecommerce.dto.LoginRequestDTO;
import com.uday.ecommerce.dto.LoginResponseDTO;
import com.uday.ecommerce.dto.RegisterRequestDTO;
import com.uday.ecommerce.service.AuthService;

import jakarta.validation.Valid;

@RestController

@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
        @Valid @RequestBody RegisterRequestDTO dto ){

            String response = authService.registerUser(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }    

    @PostMapping("/login")
    public ResponseEntity<?> loginUser( @Valid@RequestBody LoginRequestDTO dto) {
        LoginResponseDTO response = authService.loginUser(dto);
        return ResponseEntity.ok(response);
    }


}
