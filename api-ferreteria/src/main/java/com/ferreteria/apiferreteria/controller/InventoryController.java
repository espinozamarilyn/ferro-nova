
package com.ferreteria.apiferreteria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.ferreteria.apiferreteria.business.BusinessInventory;
import com.ferreteria.apiferreteria.dto.request.RequestInventoryMovement;
import com.ferreteria.apiferreteria.dto.response.ResponseInventoryMovement;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/inventory",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@PreAuthorize("hasRole('ADMIN')")
public class InventoryController {

    private final BusinessInventory businessInventory;

    public InventoryController(BusinessInventory businessInventory) {
        this.businessInventory = businessInventory;
    }

    @GetMapping("/movements")
    public ResponseEntity<List<ResponseInventoryMovement>> getAll(
            @RequestParam(required = false) String idProduct,
            @RequestParam(required = false) String movementType) {

        return ResponseEntity.ok(
            businessInventory.getAll(idProduct, movementType)
        );
    }

    @PostMapping(
        value = "/movements",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResponseInventoryMovement> registerMovement(
            @Valid @RequestBody RequestInventoryMovement request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(businessInventory.registerMovement(request));
    }
}
