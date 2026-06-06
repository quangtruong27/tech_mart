package com.quangtruong.techmart.service.impl;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.quangtruong.techmart.dto.authenticate.AuthenticationRequest;
import com.quangtruong.techmart.dto.authenticate.AuthenticationResponse;
import com.quangtruong.techmart.dto.introspect.IntrospectRequest;
import com.quangtruong.techmart.dto.introspect.IntrospectResponse;
import com.quangtruong.techmart.entity.User;
import com.quangtruong.techmart.entity.UserStatus;
import com.quangtruong.techmart.exception.AppException;
import com.quangtruong.techmart.exception.ErrorCode;
import com.quangtruong.techmart.repository.UserRepository;
import com.quangtruong.techmart.service.IAuthenticationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationServiceImpl implements IAuthenticationService {

	@Value("${jwt.signerKey}")
	@NonFinal
	String SIGNER_KEY;

	UserRepository userRepository;
	PasswordEncoder passwordEncoder;

	@Override
	public AuthenticationResponse login(AuthenticationRequest authenticationRequest) {
		User user = userRepository.findByEmail(authenticationRequest.getEmail())
				.orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));

		if (user.getStatus() == UserStatus.INACTIVE) {
			throw new AppException(ErrorCode.USER_BLOCKED);
		}

		if (!passwordEncoder.matches(authenticationRequest.getPassword(), user.getPassword())) {
			throw new AppException(ErrorCode.UNAUTHORIZED);
		}

		return AuthenticationResponse.builder()
				.token(generateToken(user))
				.build();
	}

	@Override
	public IntrospectResponse introspect(IntrospectRequest request) {
		String token = request.getToken();
		boolean isValid = true;

		try {
			isValid = verifyToken(token);
		} catch (Exception e) {
			isValid = false;
		}

		return IntrospectResponse.builder()
				.isValid(isValid)
				.build();
	}

	// Method verifyToken checks the validity of JWT token and authenticates it
	public boolean verifyToken(String token) throws JOSEException, ParseException {
		JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());

		SignedJWT signedJWT = SignedJWT.parse(token);

		Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();

		var verified = signedJWT.verify(verifier);

		return verified && expiryTime.after(new Date());
	}

	// Method verifyJWT kept as an alias for backward compatibility
	public boolean verifyJWT(String token) throws JOSEException, ParseException {
		return verifyToken(token);
	}

	// Method generateToken creates a JWT token with user details
	private String generateToken(User user) {
		JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);

		var rolesList = user.getRoles().stream()
				.map(role -> {
					String name = role.getName();
					return name.startsWith("ROLE_") ? name : "ROLE_" + name;
				})
				.collect(Collectors.toList());

		JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
				.subject(user.getId().toString())
				.issuer("sqc.com")
				.issueTime(new Date())
				.expirationTime(new Date(
						Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli()))
				.claim("email", user.getEmail())
				.claim("roles", rolesList) // roles list
				.claim("scope", getRole(user)) // scope string
				.claim("name", user.getFullName()) // user name from fullName
				.build();

		// Create payload from created claims, converting claims object to JSON format
		Payload payload = new Payload(jwtClaimsSet.toJSONObject());

		// Create JWSObject from header and payload, combining them into JWS object
		JWSObject jwsObject = new JWSObject(header, payload);

		try {
			jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));

			return jwsObject.serialize();
		} catch (JOSEException e) {
			throw new RuntimeException(e);
		}
	}

	private String getRole(User user) {
		StringJoiner stringJoiner = new StringJoiner(" ");

		user.getRoles().forEach(role -> {
			String name = role.getName();
			stringJoiner.add(name.startsWith("ROLE_") ? name : "ROLE_" + name);
		});

		return stringJoiner.toString();
	}
}
