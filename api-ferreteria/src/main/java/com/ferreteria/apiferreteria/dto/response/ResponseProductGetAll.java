
package com.ferreteria.apiferreteria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityProduct;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseProductGetAll {

    private String idProduct;
    private String code;
    private String barcode;
    private String name;
    private String description;

    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal stock;
    private BigDecimal minStock;

    private Boolean status;

    private String idCategory;
    private String categoryName;

    private String idBrand;
    private String brandName;

    private String idUnit;
    private String unitName;
    private String unitAbbreviation;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ResponseProductGetAll from(EntityProduct product) {

        ResponseProductGetAll response = new ResponseProductGetAll();

        response.setIdProduct(product.getIdProduct());
        response.setCode(product.getCode());
        response.setBarcode(product.getBarcode());
        response.setName(product.getName());
        response.setDescription(product.getDescription());

        response.setPurchasePrice(product.getPurchasePrice());
        response.setSalePrice(product.getSalePrice());
        response.setStock(product.getStock());
        response.setMinStock(product.getMinStock());

        response.setStatus(product.getStatus());

        response.setIdCategory(product.getCategory().getIdCategory());
        response.setCategoryName(product.getCategory().getName());

        if (product.getBrand() != null) {
            response.setIdBrand(product.getBrand().getIdBrand());
            response.setBrandName(product.getBrand().getName());
        }

        response.setIdUnit(product.getUnit().getIdUnit());
        response.setUnitName(product.getUnit().getName());
        response.setUnitAbbreviation(product.getUnit().getAbbreviation());

        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        return response;
    }
}
