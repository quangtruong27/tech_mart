package com.quangtruong.techmart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quangtruong.techmart.dto.PageResponse;
import com.quangtruong.techmart.dto.role.RoleRequest;
import com.quangtruong.techmart.dto.role.RoleResponse;
import com.quangtruong.techmart.service.IRoleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoleController.class)
@Import(com.quangtruong.techmart.config.SecurityConfig.class)
class RoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IRoleService roleService;

    @Test
    void createRole_Admin_Success() throws Exception {
        RoleRequest request = RoleRequest.builder()
                .name("MANAGER")
                .description("Store Manager")
                .build();
        RoleResponse response = RoleResponse.builder()
                .id(3L)
                .name("MANAGER")
                .description("Store Manager")
                .build();

        when(roleService.createRole(any(RoleRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("MANAGER"));
    }

    @Test
    void createRole_Customer_Forbidden() throws Exception {
        RoleRequest request = RoleRequest.builder().name("MANAGER").build();

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateRole_Admin_Success() throws Exception {
        RoleRequest request = RoleRequest.builder()
                .name("SUPER_MANAGER")
                .description("Super Manager")
                .build();
        RoleResponse response = RoleResponse.builder()
                .id(3L)
                .name("SUPER_MANAGER")
                .description("Super Manager")
                .build();

        when(roleService.updateRole(eq(3L), any(RoleRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/roles/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("SUPER_MANAGER"));
    }

    @Test
    void deleteRole_Admin_Success() throws Exception {
        doNothing().when(roleService).deleteRole(3L);

        mockMvc.perform(delete("/api/roles/3")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Role has been deleted successfully"));
    }

    @Test
    void getRole_Admin_Success() throws Exception {
        RoleResponse response = RoleResponse.builder()
                .id(3L)
                .name("MANAGER")
                .description("Store Manager")
                .build();

        when(roleService.getRole(3L)).thenReturn(response);

        mockMvc.perform(get("/api/roles/3")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("MANAGER"));
    }

    @Test
    void getRoles_Admin_Success() throws Exception {
        RoleResponse response = RoleResponse.builder().id(3L).name("MANAGER").build();
        PageResponse<RoleResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(Collections.singletonList(response));

        when(roleService.getRoles(any(), anyInt(), anyInt())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/roles")
                        .param("keyword", "MAN")
                        .param("page", "1")
                        .param("size", "10")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("MANAGER"));
    }

    @Test
    void createRole_ValidationError_BadRequest() throws Exception {
        RoleRequest request = RoleRequest.builder()
                .name("") // Invalid name (blank)
                .description("Invalid role")
                .build();

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateRole_Customer_Forbidden() throws Exception {
        RoleRequest request = RoleRequest.builder()
                .name("MANAGER")
                .description("Store Manager")
                .build();

        mockMvc.perform(put("/api/roles/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteRole_Customer_Forbidden() throws Exception {
        mockMvc.perform(delete("/api/roles/3")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getRole_Customer_Forbidden() throws Exception {
        mockMvc.perform(get("/api/roles/3")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getRoles_Customer_Forbidden() throws Exception {
        mockMvc.perform(get("/api/roles")
                        .with(jwt().jwt(j -> j.subject("1"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }
}
