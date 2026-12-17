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

import com.ferreteria.apiferreteria.business.BusinessBrand;
import com.ferreteria.apiferreteria.dto.request.RequestBrandInsert;
import com.ferreteria.apiferreteria.dto.request.RequestBrandStatusUpdate;
import com.ferreteria.apiferreteria.dto.response.ResponseBrandData;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/brands",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@PreAuthorize("hasRole('ADMIN')")
public class BrandController {

    private final BusinessBrand businessBrand;

    public BrandController(BusinessBrand businessBrand) {
        this.businessBrand = businessBrand;
    }

    // LISTAR Y FILTRAR

    @GetMapping
    public ResponseEntity<List<ResponseBrandData>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status) {

        return ResponseEntity.ok(
            businessBrand.getAll(name, status)
        );
    }

    // CONSULTAR POR ID

    @GetMapping("/{idBrand}")
    public ResponseEntity<ResponseBrandData> getById(
            @PathVariable String idBrand) {

        return ResponseEntity.ok(
            businessBrand.getById(idBrand)
        );
    }

    // REGISTRAR
    
    @ApiResponse(
    	    responseCode = "201",
    	    description = "Marca creada correctamente"
    	)
    
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseBrandData> insert(
            @Valid @RequestBody RequestBrandInsert request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessBrand.insert(request));
    }

    // ACTUALIZAR

    @PutMapping(
        value = "/{idBrand}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseBrandData> update(
            @PathVariable String idBrand,
            @Valid @RequestBody RequestBrandInsert request) {

        return ResponseEntity.ok(
            businessBrand.update(idBrand, request)
        );
    }

    // ACTIVAR / DESACTIVAR

    @PatchMapping(
        value = "/{idBrand}/status",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseMessage> changeStatus(
            @PathVariable String idBrand,
            @Valid @RequestBody RequestBrandStatusUpdate request) {

        return ResponseEntity.ok(
            businessBrand.changeStatus(idBrand, request)
        );
    }
}