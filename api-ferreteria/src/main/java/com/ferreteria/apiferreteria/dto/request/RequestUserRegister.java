
package com.ferreteria.apiferreteria.dto.request;

import com.ferreteria.apiferreteria.staticdata.EnumRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestUserRegister {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 70)
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio.")
    @Size(max = 70)
    private String surName;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "El correo electrónico no es válido.")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "La contraseña es obligatoria.")
    @Size(min = 8, max = 72,
          message = "La contraseña debe tener entre 8 y 72 caracteres.")
    private String password;

    @NotNull(message = "El rol es obligatorio.")
    private EnumRole role;
}
