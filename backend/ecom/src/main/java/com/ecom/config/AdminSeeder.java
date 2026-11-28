package com.ecom.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ecom.entity.User;
import com.ecom.entity.UserRole;
import com.ecom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Creates the first ADMIN account on startup if ADMIN_EMAIL and ADMIN_PASSWORD are set.
 * Does nothing if they are empty or if that user already exists.
 */
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.email:}")
	private String adminEmail;
	@Value("${app.admin.password:}")
	private String adminPassword;

	@Override
	public void run(ApplicationArguments args) {
		if (adminEmail.isBlank() || adminPassword.isBlank()) {
			return;
		}
		if (adminPassword.length() < 8) {
			throw new IllegalStateException("ADMIN_PASSWORD must be at least 8 characters");
		}
		String email = adminEmail.trim().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			return;
		}
		User admin = new User();
		admin.setEmail(email);
		admin.setPassword(passwordEncoder.encode(adminPassword));
		admin.setFirstName("Admin");
		admin.setLastName("User");
		admin.setRole(UserRole.ADMIN);
		admin.setActive(true);
		userRepository.save(admin);
		log.info("Created initial admin user {}", email);
	}
}
