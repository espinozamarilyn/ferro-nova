
package com.ferreteria.apiferreteria.dto.response;

import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityCategory;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseCategoryData {

    private String idCategory;

    private String name;

    private String description;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static ResponseCategoryData from(
            EntityCategory category) {

        ResponseCategoryData response =
                new ResponseCategoryData();

        response.setIdCategory(category.getIdCategory());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setStatus(category.getStatus());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }
}
