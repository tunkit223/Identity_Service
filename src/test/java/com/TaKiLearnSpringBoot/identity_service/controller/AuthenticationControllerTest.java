
package com.TaKiLearnSpringBoot.identity_service.controller;

import com.TaKiLearnSpringBoot.identity_service.dto.request.AuthenticationRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.IntrospectRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.LogoutRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.RefreshRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.AuthenticationResponse;
import com.TaKiLearnSpringBoot.identity_service.dto.response.IntrospectResponse;
import com.TaKiLearnSpringBoot.identity_service.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @InjectMocks
    private AuthenticationController authenticationController;

    @Mock
    private AuthenticationService authenticationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Khởi tạo mock cho controller
        mockMvc = MockMvcBuilders.standaloneSetup(authenticationController).build();
    }

    // Test cho endpoint /auth/token - xác thực người dùng
    @Test
    void authenticate_validRequest_returnsToken() throws Exception {
        // Dữ liệu giả lập cho request và response
        AuthenticationRequest request = new AuthenticationRequest("testuser", "password");
        AuthenticationResponse response = AuthenticationResponse.builder()
                .token("test-token")
                .authenticated(true)
                .build();

        // Giả lập phương thức authenticate của service
        when(authenticationService.authenticate(any(AuthenticationRequest.class))).thenReturn(response);

        // Thực hiện request và kiểm tra kết quả
        mockMvc.perform(post("/auth/token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.token").value("test-token"))
                .andExpect(jsonPath("$.result.authenticated").value(true));
    }

    // Test cho endpoint /auth/introspect - kiểm tra tính hợp lệ của token
    @Test
    void introspect_validToken_returnsValidResponse() throws Exception {
        // Dữ liệu giả lập cho request và response
        IntrospectRequest request = new IntrospectRequest("valid-token");
        IntrospectResponse response = new IntrospectResponse(true);

        // Giả lập phương thức introspect của service
        when(authenticationService.introspect(any(IntrospectRequest.class))).thenReturn(response);

        // Thực hiện request và kiểm tra kết quả
        mockMvc.perform(post("/auth/introspect")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.valid").value(true));
    }

    // Test cho endpoint /auth/logout - đăng xuất
    @Test
    void logout_validToken_returnsSuccess() throws Exception {
        // Dữ liệu giả lập cho request
        LogoutRequest request = new LogoutRequest("valid-token");

        // Thực hiện request và kiểm tra kết quả
        mockMvc.perform(post("/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // Test cho endpoint /auth/refresh - làm mới token
    @Test
    void refresh_validToken_returnsNewToken() throws Exception {
        // Dữ liệu giả lập cho request và response
        RefreshRequest request = new RefreshRequest("valid-token");
        AuthenticationResponse response = AuthenticationResponse.builder()
                .token("new-test-token")
                .authenticated(true)
                .build();

        // Giả lập phương thức refreshToken của service
        when(authenticationService.refreshToken(any(RefreshRequest.class))).thenReturn(response);

        // Thực hiện request và kiểm tra kết quả
        mockMvc.perform(post("/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.token").value("new-test-token"))
                .andExpect(jsonPath("$.result.authenticated").value(true));
    }
}
