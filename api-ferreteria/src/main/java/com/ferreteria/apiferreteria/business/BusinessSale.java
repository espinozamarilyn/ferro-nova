package com.ferreteria.apiferreteria.business;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestSaleItem;
import com.ferreteria.apiferreteria.dto.request.RequestSaleRegister;
import com.ferreteria.apiferreteria.dto.response.ResponseSale;
import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;
import com.ferreteria.apiferreteria.entity.EntityProduct;
import com.ferreteria.apiferreteria.entity.EntitySale;
import com.ferreteria.apiferreteria.entity.EntitySaleDetail;
import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.repository.RepositoryInventoryMovement;
import com.ferreteria.apiferreteria.repository.RepositoryProduct;
import com.ferreteria.apiferreteria.repository.RepositorySale;
import com.ferreteria.apiferreteria.repository.RepositorySaleDetail;
import com.ferreteria.apiferreteria.repository.RepositoryUser;
import com.ferreteria.apiferreteria.security.CurrentUserService;
import com.ferreteria.apiferreteria.staticdata.EnumMovementType;

@Service
public class BusinessSale {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final RepositorySale repositorySale;
    private final RepositorySaleDetail repositorySaleDetail;
    private final RepositoryProduct repositoryProduct;
    private final RepositoryInventoryMovement repositoryInventoryMovement;
    private final RepositoryUser repositoryUser;
    private final CurrentUserService currentUserService;

    public BusinessSale(
            RepositorySale repositorySale,
            RepositorySaleDetail repositorySaleDetail,
            RepositoryProduct repositoryProduct,
            RepositoryInventoryMovement repositoryInventoryMovement,
            RepositoryUser repositoryUser,
            CurrentUserService currentUserService) {

        this.repositorySale = repositorySale;
        this.repositorySaleDetail = repositorySaleDetail;
        this.repositoryProduct = repositoryProduct;
        this.repositoryInventoryMovement = repositoryInventoryMovement;
        this.repositoryUser = repositoryUser;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public ResponseSale register(RequestSaleRegister request) {

        EntityUser user = getCurrentUser();

        Set<String> productIds = new HashSet<>();

        for (RequestSaleItem item : request.getItems()) {
            if (!productIds.add(item.getIdProduct())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede repetir un producto en la misma venta."
                );
            }
        }

        EntitySale sale = new EntitySale();
        sale.setIdSale(UUID.randomUUID().toString());
        sale.setUser(user);
        sale.setSaleDate(LocalDateTime.now());
        sale.setPaymentMethod(request.getPaymentMethod());
        sale.setTotal(ZERO.setScale(2, RoundingMode.HALF_UP));

        repositorySale.save(sale);

        BigDecimal total = ZERO;
        List<EntitySaleDetail> details = new ArrayList<>();

        // Se ordenan los IDs para reducir el riesgo de bloqueos cruzados
        // cuando dos ventas contienen varios productos en distinto orden.
        List<RequestSaleItem> items = request.getItems()
            .stream()
            .sorted(Comparator.comparing(RequestSaleItem::getIdProduct))
            .toList();

        for (RequestSaleItem item : items) {

            EntityProduct product = repositoryProduct
                .findByIdForUpdate(item.getIdProduct())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Uno de los productos de la venta no existe."
                ));

            if (!Boolean.TRUE.equals(product.getStatus())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede vender un producto desactivado: "
                        + product.getName()
                );
            }

            BigDecimal quantity = item.getQuantity();
            BigDecimal stockBefore = product.getStock() == null
                ? ZERO
                : product.getStock();

            if (stockBefore.compareTo(quantity) < 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock insuficiente para el producto: "
                        + product.getName()
                );
            }

            BigDecimal unitPrice = product.getSalePrice();

            if (unitPrice == null || unitPrice.signum() <= 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El producto no tiene un precio de venta válido: "
                        + product.getName()
                );
            }

            BigDecimal subtotal = unitPrice
                .multiply(quantity)
                .setScale(2, RoundingMode.HALF_UP);

            total = total.add(subtotal);

            EntitySaleDetail detail = new EntitySaleDetail();
            detail.setIdSaleDetail(UUID.randomUUID().toString());
            detail.setSale(sale);
            detail.setProduct(product);
            detail.setQuantity(quantity);
            detail.setUnitPrice(unitPrice);
            detail.setSubtotal(subtotal);
            details.add(detail);

            BigDecimal stockAfter = stockBefore.subtract(quantity);
            product.setStock(stockAfter);
            repositoryProduct.save(product);

            EntityInventoryMovement movement =
                new EntityInventoryMovement();

            movement.setIdInventoryMovement(UUID.randomUUID().toString());
            movement.setProduct(product);
            movement.setUser(user);
            movement.setMovementType(EnumMovementType.SALIDA);
            movement.setQuantity(quantity);
            movement.setStockBefore(stockBefore);
            movement.setStockAfter(stockAfter);
            movement.setReferenceType("VENTA");
            movement.setReferenceId(sale.getIdSale());
            movement.setDescription("Salida por venta " + sale.getIdSale());

            repositoryInventoryMovement.save(movement);
        }

        sale.setTotal(total.setScale(2, RoundingMode.HALF_UP));
        sale.setDetails(details);

        repositorySaleDetail.saveAll(details);
        repositorySale.save(sale);

        return ResponseSale.from(sale);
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
}