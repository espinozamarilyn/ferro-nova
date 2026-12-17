
package com.ferreteria.apiferreteria.business;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestInventoryMovement;
import com.ferreteria.apiferreteria.dto.response.ResponseInventoryMovement;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;
import com.ferreteria.apiferreteria.entity.EntityProduct;
import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.repository.RepositoryInventoryMovement;
import com.ferreteria.apiferreteria.repository.RepositoryProduct;
import com.ferreteria.apiferreteria.repository.RepositoryUser;
import com.ferreteria.apiferreteria.security.CurrentUserService;
import com.ferreteria.apiferreteria.staticdata.EnumMovementType;

@Service
public class BusinessInventory {

    private final RepositoryInventoryMovement repositoryInventoryMovement;
    private final RepositoryProduct repositoryProduct;
    private final RepositoryUser repositoryUser;
    private final CurrentUserService currentUserService;

    public BusinessInventory(
            RepositoryInventoryMovement repositoryInventoryMovement,
            RepositoryProduct repositoryProduct,
            RepositoryUser repositoryUser,
            CurrentUserService currentUserService) {

        this.repositoryInventoryMovement = repositoryInventoryMovement;
        this.repositoryProduct = repositoryProduct;
        this.repositoryUser = repositoryUser;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<ResponseInventoryMovement> getAll(
            String idProduct,
            String movementType) {

        return repositoryInventoryMovement
            .search(idProduct, movementType)
            .stream()
            .map(ResponseInventoryMovement::from)
            .toList();
    }

    @Transactional
    public ResponseInventoryMovement registerMovement(
            RequestInventoryMovement request) {

        EntityUser user = getCurrentUser();

        EntityProduct product = repositoryProduct
            .findByIdForUpdate(request.getIdProduct())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "El producto solicitado no existe."
            ));

        if (!Boolean.TRUE.equals(product.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se pueden registrar movimientos para un producto desactivado."
            );
        }

        BigDecimal stockBefore = product.getStock();
        BigDecimal quantity = request.getQuantity();

        BigDecimal stockAfter;

        switch (request.getMovementType()) {

            case ENTRADA:
                stockAfter = stockBefore.add(quantity);
                break;

            case SALIDA:
                if (stockBefore.compareTo(quantity) < 0) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No hay stock suficiente para realizar esta salida."
                    );
                }

                stockAfter = stockBefore.subtract(quantity);
                break;

            case AJUSTE:
                // En un ajuste, quantity representa el stock
                // real contado físicamente.
                stockAfter = quantity;
                break;

            default:
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de movimiento no es válido."
                );
        }

        BigDecimal movementQuantity =
            stockAfter.subtract(stockBefore).abs();

        product.setStock(stockAfter);

        EntityInventoryMovement movement =
            new EntityInventoryMovement();

        movement.setIdInventoryMovement(
            UUID.randomUUID().toString()
        );

        movement.setProduct(product);
        movement.setUser(user);
        movement.setMovementType(request.getMovementType());
        movement.setQuantity(movementQuantity);
        movement.setStockBefore(stockBefore);
        movement.setStockAfter(stockAfter);
        movement.setDescription(normalize(request.getDescription()));

        movement.setReferenceType("MANUAL");

        repositoryProduct.save(product);

        EntityInventoryMovement savedMovement =
            repositoryInventoryMovement.save(movement);

        return ResponseInventoryMovement.from(savedMovement);
    }

    private EntityUser getCurrentUser() {

        String email = currentUserService.email()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "No se pudo identificar al usuario autenticado."
            ));

        EntityUser user = repositoryUser
            .findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El usuario no tiene un perfil registrado en la ferretería."
            ));

        if (!Boolean.TRUE.equals(user.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "La cuenta del usuario se encuentra desactivada."
            );
        }

        return user;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
