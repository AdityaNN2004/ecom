package com.ecom.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecom.dto.LoginRequest;
import com.ecom.dto.RegisterRequest;
import com.ecom.entity.User;
import com.ecom.repository.UserRepository;
import com.ecom.security.JwtService;

class AuthServiceImplTest {
	private JwtService jwtService;
	private PasswordEncoder passwordEncoder;
	private UserRepository userRepository;
	private AuthenticationManager authenticationManager;
	private AuthServiceImpl service;

	@BeforeEach
	void setUp() {
		jwtService = mock(JwtService.class);
		passwordEncoder = mock(PasswordEncoder.class);
		userRepository = mock(UserRepository.class);
		authenticationManager = mock(AuthenticationManager.class);
		service = new AuthServiceImpl(jwtService, passwordEncoder, userRepository, authenticationManager);
	}

	@Test
	void loginIssuesTokenEvenThoughPrincipalIsSpringUser() {
		// Regression test: the authenticated principal is Spring Security's User, not our entity.
		org.springframework.security.core.userdetails.User principal =
				(org.springframework.security.core.userdetails.User) org.springframework.security.core.userdetails.User
						.withUsername("a@b.com").password("x").roles("CUSTOMER").build();
		Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, List.of());
		when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);
		User entity = new User();
		entity.setEmail("a@b.com");
		when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(entity));
		when(jwtService.generateToken(entity)).thenReturn("jwt");

		Optional<String> token = service.login(new LoginRequest(" A@B.com ", "pw"));

		assertEquals(Optional.of("jwt"), token);
	}

	@Test
	void loginWithBadCredentialsReturnsEmpty() {
		when(authenticationManager.authenticate(any(Authentication.class)))
				.thenThrow(new BadCredentialsException("bad"));

		assertTrue(service.login(new LoginRequest("a@b.com", "wrong")).isEmpty());
		verify(jwtService, never()).generateToken(any(User.class));
	}

	@Test
	void registerWithExistingEmailReturnsEmpty() {
		when(userRepository.existsByEmail("a@b.com")).thenReturn(true);
		RegisterRequest request = new RegisterRequest();
		request.setEmail("A@b.com");
		request.setPassword("password1");
		request.setFirstName("A");
		request.setLastName("B");

		assertTrue(service.register(request).isEmpty());
		verify(userRepository, never()).save(any(User.class));
	}
}
