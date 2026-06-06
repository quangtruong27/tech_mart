package com.quangtruong.coretech.service;

import com.quangtruong.coretech.dto.authenticate.AuthenticationRequest;
import com.quangtruong.coretech.dto.authenticate.AuthenticationResponse;
import com.quangtruong.coretech.dto.introspect.IntrospectRequest;
import com.quangtruong.coretech.dto.introspect.IntrospectResponse;

public interface IAuthenticationService {
	AuthenticationResponse login(AuthenticationRequest authenticationRequest);

	IntrospectResponse introspect(IntrospectRequest request);
}
