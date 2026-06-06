package com.quangtruong.techmart.service;

import com.quangtruong.techmart.dto.authenticate.AuthenticationRequest;
import com.quangtruong.techmart.dto.authenticate.AuthenticationResponse;
import com.quangtruong.techmart.dto.introspect.IntrospectRequest;
import com.quangtruong.techmart.dto.introspect.IntrospectResponse;

public interface IAuthenticationService {
	AuthenticationResponse login(AuthenticationRequest authenticationRequest);

	IntrospectResponse introspect(IntrospectRequest request);
}
