
package com.ferreteria.apiferreteria.business;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestInventoryMovement;
import com.ferreteria.apiferreteria.dto.response.ResponseInventoryMovement;
import com.ferreteria.apiferreteria.entity.EntityInventoryMovement;
import com.ferreteria.apiferreteria.entity.EntityProduct;
import com.ferreteria.apiferreteria.entity.EntityUser;
import com.ferreteria.apiferreteria.repository.RepositoryInventoryMovement;
import com.ferreteria.apiferreteria.repository.RepositoryProduct;
import com.ferreteria.apiferreteria.repository.RepositoryUser;
import com.ferreteria.apiferreteria.security.CurrentUserService;
import com.ferreteria.apiferreteria.staticdata.EnumMovementType;

@ExtendWith(MockitoExtension.class)
class BusinessInventoryTest {

    @Mock
    private RepositoryInventoryMovement repositoryInventoryMovement;

    @Mock
    private RepositoryProduct repositoryProduct;

    @Mock
    private RepositoryUser repositoryUser;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private BusinessInventory businessInventory;

    private EntityProduct product;
    private EntityUser user;

    @BeforeEach
    void setUp() {
        product = new EntityProduct();
        product.setIdProduct("PROD-01");
        product.setCode("TOR-01");
        product.setName("Taladro");
        product.setStock(new BigDecimal("10.000"));
        product.setStatus(true);

        user = new EntityUser();
        user.setIdUser("USER-01");
        user.setEmail("admin@ferreteria.com");
        user.setStatus(true);
    }

    private RequestInventoryMovement createRequest(
            EnumMovementType type,
            String quantity) {

        RequestInventoryMovement request =
            new RequestInventoryMovement();

        request.setIdProduct("PROD-01");
        request.setMovementType(type);
        request.setQuantity(new BigDecimal(quantity));
        request.setDescription(" Movimiento de prueba ");

        return request;
    }

    private void prepareValidUserAndProduct() {

        when(currentUserService.email())
            .thenReturn(Optional.of("admin@ferreteria.com"));

        when(repositoryUser.findByEmailIgnoreCase(
                "admin@ferreteria.com"))
            .thenReturn(Optional.of(user));

        when(repositoryProduct.findByIdForUpdate("PROD-01"))
            .thenReturn(Optional.of(product));

        lenient().when(repositoryInventoryMovement.save(
        any(EntityInventoryMovement.class)))
    .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registerEntryShouldIncreaseStock() {

        prepareValidUserAndProduct();

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseInventoryMovement response =
            businessInventory.registerMovement(request);

        assertEquals(new BigDecimal("15.000"), product.getStock());
        assertEquals(new BigDecimal("10.000"), response.getStockBefore());
        assertEquals(new BigDecimal("15.000"), response.getStockAfter());
        assertEquals(new BigDecimal("5.000"), response.getQuantity());
        assertEquals("ENTRADA", response.getMovementType());
        assertEquals("MANUAL", response.getReferenceType());
        assertEquals("Movimiento de prueba", response.getDescription());

        verify(repositoryProduct).save(product);
        verify(repositoryInventoryMovement).save(
            any(EntityInventoryMovement.class));
    }

    @Test
    void registerExitShouldDecreaseStock() {

        prepareValidUserAndProduct();

        RequestInventoryMovement request =
            createRequest(EnumMovementType.SALIDA, "4.000");

        ResponseInventoryMovement response =
            businessInventory.registerMovement(request);

        assertEquals(new BigDecimal("6.000"), product.getStock());
        assertEquals(new BigDecimal("10.000"), response.getStockBefore());
        assertEquals(new BigDecimal("6.000"), response.getStockAfter());
        assertEquals(new BigDecimal("4.000"), response.getQuantity());
        assertEquals("SALIDA", response.getMovementType());
    }

    @Test
    void registerAdjustmentShouldReplaceStock() {

        prepareValidUserAndProduct();

        RequestInventoryMovement request =
            createRequest(EnumMovementType.AJUSTE, "7.000");

        ResponseInventoryMovement response =
            businessInventory.registerMovement(request);

        assertEquals(new BigDecimal("7.000"), product.getStock());
        assertEquals(new BigDecimal("10.000"), response.getStockBefore());
        assertEquals(new BigDecimal("7.000"), response.getStockAfter());
        assertEquals(new BigDecimal("3.000"), response.getQuantity());
        assertEquals("AJUSTE", response.getMovementType());
    }

    @Test
    void registerExitShouldRejectInsufficientStock() {

        prepareValidUserAndProduct();

        RequestInventoryMovement request =
            createRequest(EnumMovementType.SALIDA, "15.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(new BigDecimal("10.000"), product.getStock());

        verify(repositoryProduct, never()).save(any());
        verify(repositoryInventoryMovement, never()).save(any());
    }

    @Test
    void registerMovementShouldRejectInactiveProduct() {

        prepareValidUserAndProduct();
        product.setStatus(false);

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(repositoryProduct, never()).save(any());
        verify(repositoryInventoryMovement, never()).save(any());
    }

    @Test
    void registerMovementShouldRejectMissingProduct() {

        when(currentUserService.email())
            .thenReturn(Optional.of("admin@ferreteria.com"));

        when(repositoryUser.findByEmailIgnoreCase(
                "admin@ferreteria.com"))
            .thenReturn(Optional.of(user));

        when(repositoryProduct.findByIdForUpdate("PROD-01"))
            .thenReturn(Optional.empty());

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(repositoryProduct, never()).save(any());
        verify(repositoryInventoryMovement, never()).save(any());
    }

    @Test
    void registerMovementShouldRejectUnauthenticatedUser() {

        when(currentUserService.email())
            .thenReturn(Optional.empty());

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verifyNoInteractions(repositoryUser, repositoryProduct,
            repositoryInventoryMovement);
    }

    @Test
    void registerMovementShouldRejectUnregisteredUser() {

        when(currentUserService.email())
            .thenReturn(Optional.of("admin@ferreteria.com"));

        when(repositoryUser.findByEmailIgnoreCase(
                "admin@ferreteria.com"))
            .thenReturn(Optional.empty());

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verifyNoInteractions(repositoryProduct,
            repositoryInventoryMovement);
    }

    @Test
    void registerMovementShouldRejectInactiveUser() {

        user.setStatus(false);

        when(currentUserService.email())
            .thenReturn(Optional.of("admin@ferreteria.com"));

        when(repositoryUser.findByEmailIgnoreCase(
                "admin@ferreteria.com"))
            .thenReturn(Optional.of(user));

        RequestInventoryMovement request =
            createRequest(EnumMovementType.ENTRADA, "5.000");

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> businessInventory.registerMovement(request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verifyNoInteractions(repositoryProduct,
            repositoryInventoryMovement);
    }
}
