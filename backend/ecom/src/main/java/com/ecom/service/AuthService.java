package com.ecom.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ecom.dto.LoginRequest;
import com.ecom.dto.RegisterRequest;

@Service
public interface AuthService{
	Optional<String> register(RegisterRequest request);
	Optional<String> login(LoginRequest request);
}
