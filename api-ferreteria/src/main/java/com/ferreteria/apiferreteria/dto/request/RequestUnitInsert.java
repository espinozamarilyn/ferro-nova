package com.ferreteria.apiferreteria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RequestUnitInsert {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 70, message = "El nombre no debe superar los 70 caracteres")
    private String name;

    @NotBlank(message = "La abreviatura es obligatoria")
    @Size(max = 15, message = "La abreviatura no debe superar los 15 caracteres")
    private String abbreviation;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }
}