
package com.proyecto.saludBucal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.saludBucal.dto.request.LoginRequest;
import com.proyecto.saludBucal.dto.response.LoginResponse;
import com.proyecto.saludBucal.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        System.out.println(">>> LLEGÓ AL AUTH CONTROLLER");
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
