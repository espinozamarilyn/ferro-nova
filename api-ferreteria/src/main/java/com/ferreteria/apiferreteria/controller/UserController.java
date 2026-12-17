
package com.ferreteria.apiferreteria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ferreteria.apiferreteria.business.BusinessUser;

import com.ferreteria.apiferreteria.dto.request.RequestUserChangePassword;
import com.ferreteria.apiferreteria.dto.request.RequestUserRegister;
import com.ferreteria.apiferreteria.dto.request.RequestUserStatusUpdate;
import com.ferreteria.apiferreteria.dto.request.RequestUserUpdate;

import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.dto.response.ResponseUserData;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
@RestController
@RequestMapping(
    value = "/api/users",
    produces = MediaType.APPLICATION_JSON_VALUE
)
public class UserController {

    private final BusinessUser businessUser;

    public UserController(BusinessUser businessUser) {
        this.businessUser = businessUser;
    }

    // CONSULTAR USUARIO AUTENTICADO
    @GetMapping("/me")
    public ResponseEntity<ResponseUserData> getMe() {

        return ResponseEntity.ok(
            businessUser.getAuthenticatedUser()
        );
    }

    // REGISTRAR USUARIO
    @ApiResponse(
    	    responseCode = "201",
    	    description = "Usuario creado correctamente"
    	)
    
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseUserData> register(
            @Valid @RequestBody RequestUserRegister request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessUser.register(request));
    }

    // LISTAR USUARIOS
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ResponseUserData>> getAll() {

        return ResponseEntity.ok(
            businessUser.getAll()
        );
    }

    // CONSULTAR USUARIO POR ID
    @GetMapping("/{idUser}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseUserData> getById(
            @PathVariable String idUser) {

        return ResponseEntity.ok(
            businessUser.getById(idUser)
        );
    }

    // ACTUALIZAR USUARIO
    @PutMapping(
        value = "/{idUser}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseUserData> update(
            @PathVariable String idUser,
            @Valid @RequestBody RequestUserUpdate request) {

        return ResponseEntity.ok(
            businessUser.update(idUser, request)
        );
    }

    // ACTIVAR / DESACTIVAR USUARIO
    @PatchMapping(
        value = "/{idUser}/status",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseMessage> changeStatus(
            @PathVariable String idUser,
            @Valid @RequestBody RequestUserStatusUpdate request) {

        return ResponseEntity.ok(
            businessUser.changeStatus(idUser, request)
        );
    }

    // CAMBIAR CONTRASEÑA
    @PatchMapping(
        value = "/me/password",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseMessage> changePassword(
            @Valid @RequestBody RequestUserChangePassword request) {

        return ResponseEntity.ok(
            businessUser.changePassword(request)
        );
    }
}
