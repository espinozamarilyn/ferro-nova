
package com.ferreteria.apiferreteria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.ferreteria.apiferreteria.business.BusinessProduct;
import com.ferreteria.apiferreteria.dto.request.RequestProductInsert;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.dto.response.ResponseProductGetAll;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/products",
    produces = MediaType.APPLICATION_JSON_VALUE
)
public class ProductController {

    private final BusinessProduct businessProduct;

    public ProductController(BusinessProduct businessProduct) {
        this.businessProduct = businessProduct;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<List<ResponseProductGetAll>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String idCategory,
            @RequestParam(required = false) String idBrand,
            @RequestParam(required = false) Boolean status,
            @RequestParam(required = false) Boolean lowStock) {

        return ResponseEntity.ok(
            businessProduct.getAll(
                search, idCategory, idBrand, status, lowStock
            )
        );
    }

    @GetMapping("/{idProduct}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<ResponseProductGetAll> getById(
            @PathVariable String idProduct) {

        return ResponseEntity.ok(
            businessProduct.getById(idProduct)
        );
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseProductGetAll> insert(
            @Valid @RequestBody RequestProductInsert request) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(businessProduct.insert(request));
    }

    @PutMapping(
        value = "/{idProduct}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseProductGetAll> update(
            @PathVariable String idProduct,
            @Valid @RequestBody RequestProductInsert request) {

        return ResponseEntity.ok(
            businessProduct.update(idProduct, request)
        );
    }

    @PatchMapping(
        value = "/{idProduct}/status",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseMessage> changeStatus(
            @PathVariable String idProduct,
            @RequestParam Boolean status) {

        return ResponseEntity.ok(
            businessProduct.changeStatus(idProduct, status)
        );
    }
}
