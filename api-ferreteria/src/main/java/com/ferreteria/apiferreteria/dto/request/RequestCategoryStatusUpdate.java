
package com.ferreteria.apiferreteria.dto.request;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCategoryStatusUpdate {

    @NotNull(message = "El estado es obligatorio.")
    private Boolean status;
}
