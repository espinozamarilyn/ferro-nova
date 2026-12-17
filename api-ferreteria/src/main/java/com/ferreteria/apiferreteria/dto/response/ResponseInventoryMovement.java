
package com.ferreteria.apiferreteria.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseInventoryMovement {

    private String idInventoryMovement;

    private String idProduct;
    private String productCode;
    private String productName;

    private String idUser;
    private String userEmail;

    private String movementType;

    private BigDecimal quantity;
    private BigDecimal stockBefore;
    private BigDecimal stockAfter;

    private String referenceType;
    private String referenceId;
    private String description;

    private LocalDateTime createdAt;

    public static ResponseInventoryMovement from(
            EntityInventoryMovement movement) {

        ResponseInventoryMovement response =
            new ResponseInventoryMovement();

        response.setIdInventoryMovement(
            movement.getIdInventoryMovement()
        );

        response.setIdProduct(
            movement.getProduct().getIdProduct()
        );

        response.setProductCode(
            movement.getProduct().getCode()
        );

        response.setProductName(
            movement.getProduct().getName()
        );

        response.setIdUser(
            movement.getUser().getIdUser()
        );

        response.setUserEmail(
            movement.getUser().getEmail()
        );

        response.setMovementType(
            movement.getMovementType().name()
        );

        response.setQuantity(movement.getQuantity());
        response.setStockBefore(movement.getStockBefore());
        response.setStockAfter(movement.getStockAfter());

        response.setReferenceType(movement.getReferenceType());
        response.setReferenceId(movement.getReferenceId());
        response.setDescription(movement.getDescription());

        response.setCreatedAt(movement.getCreatedAt());

        return response;
    }
}
