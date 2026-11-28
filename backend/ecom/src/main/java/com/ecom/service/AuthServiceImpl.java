package com.ecom.service;


import java.util.Locale;
import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecom.dto.LoginRequest;
import com.ecom.dto.RegisterRequest;
import com.ecom.entity.User;
import com.ecom.entity.UserRole;
import com.ecom.repository.UserRepository;
import com.ecom.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Transactional
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
	private final UserRepository userRepository;
	private final AuthenticationManager authenticationManager;

	@Override
	public Optional<String> register(RegisterRequest request) {
		String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
		if(userRepository.existsByEmail(email)){
			return Optional.empty();
		}
		User user = new User();
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setRole(UserRole.CUSTOMER);
		user.setActive(true);
		userRepository.save(user);
		return Optional.of(jwtService.generateToken(user));
	}

	@Override
	public Optional<String> login(LoginRequest request) {
		String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
		try {
			// Throws if the credentials are wrong or the account is disabled.
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(email, request.getPassword()));
		}
		catch(AuthenticationException e) {
			return Optional.empty();
		}
		// The authenticated principal is Spring Security's own User, not our entity, so load ours.
		return userRepository.findByEmail(email).map(jwtService::generateToken);
	}

}
