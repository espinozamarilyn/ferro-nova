
package com.ferreteria.apiferreteria.dto.response;

import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityBrand;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseBrandData {

    private String idBrand;
    private String name;
    private Boolean status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ResponseBrandData from(EntityBrand brand) {

        ResponseBrandData response = new ResponseBrandData();

        response.setIdBrand(brand.getIdBrand());
        response.setName(brand.getName());
        response.setStatus(brand.getStatus());
        response.setCreatedAt(brand.getCreatedAt());
        response.setUpdatedAt(brand.getUpdatedAt());

        return response;
    }
}
