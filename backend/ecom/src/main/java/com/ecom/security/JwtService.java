package com.ecom.security;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.ecom.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {
	private final JwtEncoder jwtEncoder;
	@Value("${app.jwt.access-token-ttl}")
	private Duration accessTokenTtl;
	public String generateToken(User user) {
		Instant instant = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("ecom-app")
				.subject(user.getEmail())
				.claim("role", user.getRole().name())
				.issuedAt(instant)
				.expiresAt(instant.plus(accessTokenTtl))
				.build();
		return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
	}
}
