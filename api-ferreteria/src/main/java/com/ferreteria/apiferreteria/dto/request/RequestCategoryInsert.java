
package com.ferreteria.apiferreteria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCategoryInsert {

    @NotBlank(message = "El nombre de la categoría es obligatorio.")
    @Size(max = 100, message = "El nombre no debe superar los 100 caracteres.")
    private String name;

    @Size(max = 500, message = "La descripción no debe superar los 500 caracteres.")
    private String description;
}
