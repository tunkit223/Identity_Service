
package com.TaKiLearnSpringBoot.identity_service.service;

import com.TaKiLearnSpringBoot.identity_service.dto.request.AuthenticationRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.IntrospectRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.LogoutRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.request.RefreshRequest;
import com.TaKiLearnSpringBoot.identity_service.dto.response.AuthenticationResponse;
import com.TaKiLearnSpringBoot.identity_service.dto.response.IntrospectResponse;
import com.TaKiLearnSpringBoot.identity_service.entity.InvalidatedToken;
import com.TaKiLearnSpringBoot.identity_service.entity.User;
import com.TaKiLearnSpringBoot.identity_service.exception.AppException;
import com.TaKiLearnSpringBoot.identity_service.repository.InvalidatedTokenRepository;
import com.TaKiLearnSpringBoot.identity_service.repository.UserRepository;
import com.nimbusds.jose.JOSEException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.text.ParseException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @InjectMocks
    private AuthenticationService authenticationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private InvalidatedTokenRepository invalidatedTokenRepository;

    private String generateTestToken(String username) {
        User user = new User();
        user.setUserName(username);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        user.setPassWord(passwordEncoder.encode("password"));
        when(userRepository.findByUserName(username)).thenReturn(Optional.of(user));
        return authenticationService.authenticate(new AuthenticationRequest(username, "password")).getToken();
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authenticationService, "SIGNER_KEY", "12345678901234567890123456789012");
        ReflectionTestUtils.setField(authenticationService, "VALID_DURATION", 3600L);
        ReflectionTestUtils.setField(authenticationService, "REFRESHABLE_DURATION", 7200L);
    }

    // Test cho trường hợp xác thực thành công
    @Test
    void authenticate_validCredentials_returnsAuthenticationResponse() {
        // Dữ liệu giả lập cho request
        AuthenticationRequest request = new AuthenticationRequest("testuser", "password");
        User user = new User();
        user.setUserName("testuser");
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        user.setPassWord(passwordEncoder.encode("password"));

        // Giả lập phương thức findByUserName của repository
        when(userRepository.findByUserName(anyString())).thenReturn(Optional.of(user));

        // Thực thi phương thức cần test
        AuthenticationResponse response = authenticationService.authenticate(request);

        // Kiểm tra kết quả
        assertNotNull(response, "Response không được null");
        assertTrue(response.isAuthenticated(), "Phải được xác thực");
        assertNotNull(response.getToken(), "Token không được null");
    }

    // Test cho trường hợp xác thực thất bại do sai mật khẩu
    @Test
    void authenticate_invalidCredentials_throwsAppException() {
        // Dữ liệu giả lập cho request
        AuthenticationRequest request = new AuthenticationRequest("testuser", "wrongpassword");
        User user = new User();
        user.setUserName("testuser");
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        user.setPassWord(passwordEncoder.encode("password"));

        // Giả lập phương thức findByUserName của repository
        when(userRepository.findByUserName(anyString())).thenReturn(Optional.of(user));

        // Thực thi và kiểm tra exception
        assertThrows(AppException.class, () -> authenticationService.authenticate(request), "Phải ném ra AppException khi sai mật khẩu");
    }

    // Test cho trường hợp introspect token hợp lệ
    @Test
    void introspect_validToken_returnsValidResponse() throws JOSEException, ParseException {
        // Tạo token hợp lệ
        String token = generateTestToken("testuser");
        IntrospectRequest request = new IntrospectRequest(token);

        // Giả lập phương thức existsById của repository
        when(invalidatedTokenRepository.existsById(anyString())).thenReturn(false);

        // Thực thi phương thức cần test
        IntrospectResponse response = authenticationService.introspect(request);

        // Kiểm tra kết quả
        assertTrue(response.isValid(), "Token phải hợp lệ");
    }

    // Test cho trường hợp introspect token không hợp lệ
    @Test
    void introspect_invalidToken_returnsInvalidResponse() throws JOSEException, ParseException {
        // Dữ liệu giả lập cho request với token không hợp lệ
        IntrospectRequest request = new IntrospectRequest("invalid-token");

        // Thực thi phương thức cần test
        IntrospectResponse response = authenticationService.introspect(request);

        // Kiểm tra kết quả
        assertFalse(response.isValid(), "Token phải không hợp lệ");
    }

    // Test cho chức năng logout
    @Test
    void logout_validToken_invalidatesToken() throws JOSEException, ParseException {
        // Tạo token hợp lệ
        String token = generateTestToken("testuser");
        LogoutRequest request = new LogoutRequest(token);

        // Giả lập phương thức existsById và save của repository
        when(invalidatedTokenRepository.existsById(anyString())).thenReturn(false);
        when(invalidatedTokenRepository.save(ArgumentMatchers.any(InvalidatedToken.class))).thenReturn(new InvalidatedToken());

        // Thực thi phương thức cần test
        authenticationService.logout(request);

        // Kiểm tra (trong trường hợp này, chỉ cần đảm bảo không có exception)
        // Có thể dùng Mockito.verify để kiểm tra phương thức save đã được gọi
    }

    // Test cho chức năng refresh token
    @Test
    void refreshToken_validToken_returnsNewToken() throws JOSEException, ParseException {
        // Tạo token hợp lệ
        String token = generateTestToken("testuser");
        RefreshRequest request = new RefreshRequest(token);
        User user = new User();
        user.setUserName("testuser");

        // Giả lập các phương thức của repository
        when(invalidatedTokenRepository.existsById(anyString())).thenReturn(false);
        when(userRepository.findByUserName("testuser")).thenReturn(Optional.of(user));
        when(invalidatedTokenRepository.save(ArgumentMatchers.any(InvalidatedToken.class))).thenReturn(new InvalidatedToken());

        // Thực thi phương thức cần test
        AuthenticationResponse response = authenticationService.refreshToken(request);

        // Kiểm tra kết quả
        assertNotNull(response, "Response không được null");
        assertTrue(response.isAuthenticated(), "Phải được xác thực");
        assertNotNull(response.getToken(), "Token mới không được null");
    }
}
