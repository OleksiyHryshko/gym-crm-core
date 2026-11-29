package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.request.ChangePasswordRequest;
import org.example.exception.GlobalExceptionHandler;
import org.example.facade.GymFacade;
import org.example.metrics.GymMetrics;
import org.example.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private GymFacade gymFacade;

    @Mock
    private GymMetrics gymMetrics;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_ValidUser_Returns200AndBearerToken() throws Exception {
        Authentication auth = new UsernamePasswordAuthenticationToken("John.Doe", "pass123456");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtService.generateToken("John.Doe")).thenReturn("jwt-token-123");

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "John.Doe")
                        .param("password", "pass123456"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, "Bearer jwt-token-123"))
                .andExpect(jsonPath("$.token").value("jwt-token-123"));

        verify(gymMetrics).incrementAuthSuccess();
    }

    @Test
    void login_InvalidCredentials_Returns401Unauthorized() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "John.Doe")
                        .param("password", "bad"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verify(gymMetrics).incrementAuthFailure();
        verifyNoInteractions(jwtService);
    }

    @Test
    void login_LockedUser_Returns423Locked() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new LockedException("User account is locked"));

        mockMvc.perform(get("/api/auth/login")
                        .param("username", "John.Doe")
                        .param("password", "bad"))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.status").value(423));

        verify(gymMetrics).incrementAuthFailure();
    }

    @Test
    void changePassword_ValidRequest_Returns200Ok() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("Coach.Mike", "oldPass123", "newPass12345");

        mockMvc.perform(put("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(gymFacade).changePassword(request);
    }

    @Test
    void changePassword_InvalidCredentials_Returns401Unauthorized() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("Coach.Mike", "wrongPass", "newPass12345");
        doThrow(new SecurityException("Authentication failed"))
                .when(gymFacade).changePassword(request);

        mockMvc.perform(put("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void changePassword_BlankOrShortPassword_Returns400BadRequest() throws Exception {
        ChangePasswordRequest invalidRequest = new ChangePasswordRequest("", "oldPass", "short");

        mockMvc.perform(put("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(gymFacade);
    }
}