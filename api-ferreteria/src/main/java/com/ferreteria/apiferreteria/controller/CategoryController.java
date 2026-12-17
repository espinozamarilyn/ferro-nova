package com.ferreteria.apiferreteria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ferreteria.apiferreteria.business.BusinessCategory;
import com.ferreteria.apiferreteria.dto.request.RequestCategoryInsert;
import com.ferreteria.apiferreteria.dto.request.RequestCategoryStatusUpdate;
import com.ferreteria.apiferreteria.dto.response.ResponseCategoryData;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/categories",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final BusinessCategory businessCategory;

    public CategoryController(
            BusinessCategory businessCategory) {

        this.businessCategory = businessCategory;
    }

    // LISTAR Y FILTRAR

    @GetMapping
    public ResponseEntity<List<ResponseCategoryData>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status) {

        return ResponseEntity.ok(
            businessCategory.getAll(name, status)
        );
    }

    // CONSULTAR POR ID

    @GetMapping("/{idCategory}")
    public ResponseEntity<ResponseCategoryData> getById(
            @PathVariable String idCategory) {

        return ResponseEntity.ok(
            businessCategory.getById(idCategory)
        );
    }

    // REGISTRAR
    @ApiResponse(
    	    responseCode = "201",
    	    description = "Categoría creada correctamente"
    	)
    
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseCategoryData> insert(
            @Valid @RequestBody RequestCategoryInsert request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessCategory.insert(request));
    }

    // ACTUALIZAR

    @PutMapping(
        value = "/{idCategory}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseCategoryData> update(
            @PathVariable String idCategory,
            @Valid @RequestBody RequestCategoryInsert request) {

        return ResponseEntity.ok(
            businessCategory.update(idCategory, request)
        );
    }

    // ACTIVAR / DESACTIVAR

    @PatchMapping(
        value = "/{idCategory}/status",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseMessage> changeStatus(
            @PathVariable String idCategory,
            @Valid @RequestBody RequestCategoryStatusUpdate request) {

        return ResponseEntity.ok(
            businessCategory.changeStatus(idCategory, request)
        );
    }
}