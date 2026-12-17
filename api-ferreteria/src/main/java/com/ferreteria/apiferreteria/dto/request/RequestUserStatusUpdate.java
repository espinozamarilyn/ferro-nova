
package com.ferreteria.apiferreteria.dto.request;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestUserStatusUpdate {

    @NotNull(message = "El estado del usuario es obligatorio.")
    private Boolean status;
}
