package com.ferreteria.apiferreteria.dto.response;

import java.math.BigDecimal;

import com.ferreteria.apiferreteria.entity.EntitySaleDetail;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseSaleDetail {

    private String idProduct;
    private String code;
    private String productName;
    private String unitAbbreviation;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public static ResponseSaleDetail from(EntitySaleDetail detail) {

        ResponseSaleDetail response = new ResponseSaleDetail();

        response.setIdProduct(detail.getProduct().getIdProduct());
        response.setCode(detail.getProduct().getCode());
        response.setProductName(detail.getProduct().getName());
        response.setUnitAbbreviation(
            detail.getProduct().getUnit().getAbbreviation()
        );
        response.setQuantity(detail.getQuantity());
        response.setUnitPrice(detail.getUnitPrice());
        response.setSubtotal(detail.getSubtotal());

        return response;
    }
}