package com.proyecto.saludBucal.service;

import com.proyecto.saludBucal.dto.request.LoginRequest;
import com.proyecto.saludBucal.dto.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);

}