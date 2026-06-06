package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.authenticate.AuthenticationRequest;
import com.quangtruong.techmart.dto.authenticate.AuthenticationResponse;
import com.quangtruong.techmart.dto.introspect.IntrospectRequest;
import com.quangtruong.techmart.dto.introspect.IntrospectResponse;
import com.quangtruong.techmart.service.IAuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IAuthenticationService authenticationService;

    @Test
    void login_Success() throws Exception {
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("admin@coretech.com")
                .password("adminpassword")
                .build();
        AuthenticationResponse response = AuthenticationResponse.builder()
                .token("mock-jwt-token")
                .build();

        when(authenticationService.login(any(AuthenticationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value("mock-jwt-token"));
    }

    @Test
    void introspect_Success() throws Exception {
        IntrospectRequest request = IntrospectRequest.builder()
                .token("mock-jwt-token")
                .build();
        IntrospectResponse response = IntrospectResponse.builder()
                .isValid(true)
                .build();

        when(authenticationService.introspect(any(IntrospectRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/introspect")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isValid").value(true));
    }
}
