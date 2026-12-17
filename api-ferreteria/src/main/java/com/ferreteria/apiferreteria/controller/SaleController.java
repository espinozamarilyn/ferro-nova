package com.ferreteria.apiferreteria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ferreteria.apiferreteria.business.BusinessSale;
import com.ferreteria.apiferreteria.dto.request.RequestSaleRegister;
import com.ferreteria.apiferreteria.dto.response.ResponseSale;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/sales",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class SaleController {

    private final BusinessSale businessSale;

    public SaleController(BusinessSale businessSale) {
        this.businessSale = businessSale;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResponseSale> register(
            @Valid @RequestBody RequestSaleRegister request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessSale.register(request));
    }
}