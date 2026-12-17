
package com.ferreteria.apiferreteria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ferreteria.apiferreteria.business.BusinessUser;

import com.ferreteria.apiferreteria.dto.request.RequestInitialAdmin;
import com.ferreteria.apiferreteria.dto.request.RequestUserLogin;

import com.ferreteria.apiferreteria.dto.response.ResponseUserLogin;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Hidden;

@Hidden
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final BusinessUser businessUser;

    public AuthController(BusinessUser businessUser) {
        this.businessUser = businessUser;
    }

    // ==========================================
    // CONFIGURAR PRIMER ADMINISTRADOR
    // ==========================================

    @PostMapping("/setup")
    public ResponseEntity<ResponseUserLogin> setup(
            @Valid @RequestBody RequestInitialAdmin request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessUser.setupInitialAdmin(request));
    }

    // ==========================================
    // INICIAR SESION
    // ==========================================

    @PostMapping("/login")
    public ResponseEntity<ResponseUserLogin> login(
            @Valid @RequestBody RequestUserLogin request) {

        return ResponseEntity.ok(
            businessUser.login(request)
        );
    }
}
