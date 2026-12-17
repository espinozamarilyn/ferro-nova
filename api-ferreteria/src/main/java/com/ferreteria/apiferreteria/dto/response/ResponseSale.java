package com.ferreteria.apiferreteria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.ferreteria.apiferreteria.entity.EntitySale;
import com.ferreteria.apiferreteria.staticdata.EnumPaymentMethod;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseSale {

    private String idSale;
    private LocalDateTime saleDate;
    private String idUser;
    private String sellerName;
    private EnumPaymentMethod paymentMethod;
    private BigDecimal total;
    private List<ResponseSaleDetail> details;

    public static ResponseSale from(EntitySale sale) {

        ResponseSale response = new ResponseSale();

        response.setIdSale(sale.getIdSale());
        response.setSaleDate(sale.getSaleDate());
        response.setIdUser(sale.getUser().getIdUser());
        response.setSellerName(
            sale.getUser().getFirstName() + " " + sale.getUser().getSurName()
        );
        response.setPaymentMethod(sale.getPaymentMethod());
        response.setTotal(sale.getTotal());
        response.setDetails(
            sale.getDetails()
                .stream()
                .map(ResponseSaleDetail::from)
                .toList()
        );

        return response;
    }
}