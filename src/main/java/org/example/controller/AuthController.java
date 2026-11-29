package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.example.dto.request.ChangePasswordRequest;
import org.example.facade.GymFacade;
import org.example.metrics.GymMetrics;
import org.example.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
@Tag(name = "Authentication", description = "Login and password management")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final GymFacade gymFacade;
    private final GymMetrics gymMetrics;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          GymFacade gymFacade,
                          GymMetrics gymMetrics) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.gymFacade = gymFacade;
        this.gymMetrics = gymMetrics;
    }

    @GetMapping("/login")
    @Operation(summary = "Authenticate user (Trainee or Trainer) and return JWT Bearer token")
    public ResponseEntity<Map<String, String>> login(
            @RequestParam("username") @NotBlank(message = "Username is required") String username,
            @RequestParam("password") @NotBlank(message = "Password is required") String password) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            gymMetrics.incrementAuthSuccess();
        } catch (AuthenticationException ex) {
            gymMetrics.incrementAuthFailure();
            throw ex;
        }

        String token = jwtService.generateToken(username);
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(Map.of("token", token));
    }

    @PutMapping("/login")
    @Operation(summary = "Change user password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        gymFacade.changePassword(request);
        return ResponseEntity.ok().build();
    }
}