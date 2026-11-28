package com.ecom.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecom.dto.AuthResponse;
import com.ecom.dto.LoginRequest;
import com.ecom.dto.RegisterRequest;
import com.ecom.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthService authService;
	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
		return authService.register(request)
				.map(token -> ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token)))
				.orElseGet(()-> ResponseEntity.status(HttpStatus.CONFLICT).build());
	}
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
		return authService.login(request)
				.map(token ->ResponseEntity.ok(new AuthResponse(token)))
				.orElseGet(()->ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}
}
