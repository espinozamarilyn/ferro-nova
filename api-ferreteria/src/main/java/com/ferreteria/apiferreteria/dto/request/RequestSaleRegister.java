package com.ferreteria.apiferreteria.dto.request;

import java.util.List;

import com.ferreteria.apiferreteria.staticdata.EnumPaymentMethod;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestSaleRegister {

    @NotNull(message = "El método de pago es obligatorio.")
    private EnumPaymentMethod paymentMethod;

    @NotEmpty(message = "La venta debe contener al menos un producto.")
    @Valid
    private List<RequestSaleItem> items;
}