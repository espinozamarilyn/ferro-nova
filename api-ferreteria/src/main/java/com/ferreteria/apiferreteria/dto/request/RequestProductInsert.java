
package com.ferreteria.apiferreteria.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestProductInsert {

    @NotBlank(message = "El código del producto es obligatorio.")
    @Size(max = 30, message = "El código no debe superar los 30 caracteres.")
    private String code;

    @Size(max = 50, message = "El código de barras no debe superar los 50 caracteres.")
    private String barcode;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 150, message = "El nombre no debe superar los 150 caracteres.")
    private String name;

    private String description;

    @NotNull(message = "El precio de compra es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio de compra no puede ser negativo.")
    @Digits(integer = 10, fraction = 2, message = "El precio de compra admite hasta 2 decimales.")
    private BigDecimal purchasePrice;

    @NotNull(message = "El precio de venta es obligatorio.")
    @DecimalMin(value = "0.00", message = "El precio de venta no puede ser negativo.")
    @Digits(integer = 10, fraction = 2, message = "El precio de venta admite hasta 2 decimales.")
    private BigDecimal salePrice;

    @NotNull(message = "El stock mínimo es obligatorio.")
    @DecimalMin(value = "0.000", message = "El stock mínimo no puede ser negativo.")
    @Digits(integer = 9, fraction = 3, message = "El stock mínimo admite hasta 3 decimales.")
    private BigDecimal minStock;

    @NotBlank(message = "La categoría es obligatoria.")
    private String idCategory;

    private String idBrand;

    @NotBlank(message = "La unidad de medida es obligatoria.")
    private String idUnit;
}
