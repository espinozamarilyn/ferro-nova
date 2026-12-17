
package com.ferreteria.apiferreteria.dto.response;

import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.staticdata.EnumRole;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseUserData {

    private String idUser;

    private String firstName;

    private String surName;

    private String email;

    private EnumRole role;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static ResponseUserData from(EntityUser user) {

        ResponseUserData response = new ResponseUserData();

        response.setIdUser(user.getIdUser());
        response.setFirstName(user.getFirstName());
        response.setSurName(user.getSurName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }
}
