
package com.ferreteria.apiferreteria.dto.request;

import java.math.BigDecimal;

import com.ferreteria.apiferreteria.staticdata.EnumMovementType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestInventoryMovement {

    @NotBlank(message = "El producto es obligatorio.")
    private String idProduct;

    @NotNull(message = "El tipo de movimiento es obligatorio.")
    private EnumMovementType movementType;

    @NotNull(message = "La cantidad es obligatoria.")
    @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero.")
    @Digits(integer = 9, fraction = 3, message = "La cantidad admite hasta 3 decimales.")
    private BigDecimal quantity;

    @Size(max = 500, message = "La descripción no debe superar los 500 caracteres.")
    private String description;
}
