package com.ferreteria.apiferreteria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.ferreteria.apiferreteria.business.BusinessUnit;
import com.ferreteria.apiferreteria.dto.request.RequestUnitInsert;
import com.ferreteria.apiferreteria.dto.response.ResponseUnitData;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
    value = "/api/units",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@PreAuthorize("hasRole('ADMIN')")
public class UnitController {

    private final BusinessUnit businessUnit;

    public UnitController(BusinessUnit businessUnit) {
        this.businessUnit = businessUnit;
    }

    // LISTAR Y FILTRAR

    @GetMapping
    public List<ResponseUnitData> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String abbreviation) {

        return businessUnit.getAll(name, abbreviation);
    }

    // CONSULTAR POR ID

    @GetMapping("/{idUnit}")
    public ResponseUnitData getById(
            @PathVariable String idUnit) {

        return businessUnit.getById(idUnit);
    }

    // REGISTRAR

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseUnitData insert(
            @Valid @RequestBody RequestUnitInsert request) {

        return businessUnit.insert(request);
    }

    // ACTUALIZAR

    @PutMapping(
        value = "/{idUnit}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseUnitData update(
            @PathVariable String idUnit,
            @Valid @RequestBody RequestUnitInsert request) {

        return businessUnit.update(idUnit, request);
    }
}