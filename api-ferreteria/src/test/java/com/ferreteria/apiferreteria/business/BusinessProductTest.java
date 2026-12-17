
package com.ferreteria.apiferreteria.business;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestProductInsert;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.dto.response.ResponseProductGetAll;
import com.ferreteria.apiferreteria.entity.EntityCategory;
import com.ferreteria.apiferreteria.entity.EntityProduct;
import com.ferreteria.apiferreteria.entity.EntityUnit;
import com.ferreteria.apiferreteria.repository.RepositoryBrand;
import com.ferreteria.apiferreteria.repository.RepositoryCategory;
import com.ferreteria.apiferreteria.repository.RepositoryProduct;
import com.ferreteria.apiferreteria.repository.RepositoryUnit;

@ExtendWith(MockitoExtension.class)
class BusinessProductTest {

    @Mock
    private RepositoryProduct repositoryProduct;

    @Mock
    private RepositoryCategory repositoryCategory;

    @Mock
    private RepositoryBrand repositoryBrand;

    @Mock
    private RepositoryUnit repositoryUnit;

    @InjectMocks
    private BusinessProduct businessProduct;

    private EntityCategory category;
    private EntityUnit unit;

    @BeforeEach
    void setUp() {
        category = new EntityCategory();
        category.setIdCategory("CAT-01");
        category.setName("Herramientas");
        category.setStatus(true);

        unit = new EntityUnit();
        unit.setIdUnit("UNI-01");
        unit.setName("Unidad");
        unit.setAbbreviation("UND");
    }

    private RequestProductInsert createRequest() {
        RequestProductInsert request = new RequestProductInsert();

        request.setCode(" TOR-01 ");
        request.setBarcode(null);
        request.setName(" Taladro ");
        request.setDescription(" Herramienta eléctrica ");
        request.setPurchasePrice(new BigDecimal("100.00"));
        request.setSalePrice(new BigDecimal("150.00"));
        request.setMinStock(new BigDecimal("5.000"));
        request.setIdCategory("CAT-01");
        request.setIdBrand(null);
        request.setIdUnit("UNI-01");

        return request;
    }

    private EntityProduct createProduct() {
        EntityProduct product = new EntityProduct();

        product.setIdProduct("PROD-01");
        product.setCode("TOR-01");
        product.setName("Taladro");
        product.setDescription("Herramienta eléctrica");
        product.setPurchasePrice(new BigDecimal("100.00"));
        product.setSalePrice(new BigDecimal("150.00"));
        product.setStock(new BigDecimal("12.000"));
        product.setMinStock(new BigDecimal("5.000"));
        product.setStatus(true);
        product.setCategory(category);
        product.setUnit(unit);

        return product;
    }

    @Test
    void insertShouldCreateProductSuccessfully() {
        RequestProductInsert request = createRequest();

        when(repositoryProduct.existsByCodeIgnoreCase("TOR-01"))
            .thenReturn(false);
        when(repositoryCategory.findById("CAT-01"))
            .thenReturn(Optional.of(category));
        when(repositoryUnit.findById("UNI-01"))
            .thenReturn(Optional.of(unit));

        ResponseProductGetAll response = businessProduct.insert(request);

        assertNotNull(response.getIdProduct());
        assertEquals("TOR-01", response.getCode());
        assertEquals("Taladro", response.getName());
        assertEquals("Herramienta eléctrica", response.getDescription());
        assertEquals(new BigDecimal("0"), response.getStock());
        assertEquals("CAT-01", response.getIdCategory());
        assertEquals("UNI-01", response.getIdUnit());
        assertTrue(response.getStatus());

        verify(repositoryProduct).save(any(EntityProduct.class));
    }

    @Test
    void insertShouldRejectDuplicateCode() {
        RequestProductInsert request = createRequest();

        when(repositoryProduct.existsByCodeIgnoreCase("TOR-01"))
            .thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessProduct.insert(request)
        );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verify(repositoryProduct, never()).save(any());
    }

    @Test
    void insertShouldRejectInactiveCategory() {
        RequestProductInsert request = createRequest();
        category.setStatus(false);

        when(repositoryProduct.existsByCodeIgnoreCase("TOR-01"))
            .thenReturn(false);
        when(repositoryCategory.findById("CAT-01"))
            .thenReturn(Optional.of(category));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessProduct.insert(request)
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(repositoryProduct, never()).save(any());
    }

    @Test
    void insertShouldRejectMissingCategory() {
        RequestProductInsert request = createRequest();

        when(repositoryProduct.existsByCodeIgnoreCase("TOR-01"))
            .thenReturn(false);
        when(repositoryCategory.findById("CAT-01"))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessProduct.insert(request)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    @Test
    void getByIdShouldReturnProduct() {
        EntityProduct product = createProduct();

        when(repositoryProduct.findById("PROD-01"))
            .thenReturn(Optional.of(product));

        ResponseProductGetAll response =
            businessProduct.getById("PROD-01");

        assertEquals("PROD-01", response.getIdProduct());
        assertEquals("Taladro", response.getName());
        assertEquals(new BigDecimal("12.000"), response.getStock());
    }

    @Test
    void getByIdShouldRejectMissingProduct() {
        when(repositoryProduct.findById("NO-EXISTE"))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessProduct.getById("NO-EXISTE")
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    @Test
    void getAllShouldReturnProducts() {
        EntityProduct product = createProduct();

        when(repositoryProduct.search(
            null, null, null, null, null
        )).thenReturn(List.of(product));

        List<ResponseProductGetAll> response =
            businessProduct.getAll(null, null, null, null, null);

        assertEquals(1, response.size());
        assertEquals("PROD-01", response.get(0).getIdProduct());
    }

    @Test
    void updateShouldPreserveExistingStock() {
        EntityProduct product = createProduct();
        RequestProductInsert request = createRequest();

        when(repositoryProduct.findById("PROD-01"))
            .thenReturn(Optional.of(product));
        when(repositoryProduct.existsByCodeIgnoreCaseAndIdProductNot(
            "TOR-01", "PROD-01"
        )).thenReturn(false);
        when(repositoryCategory.findById("CAT-01"))
            .thenReturn(Optional.of(category));
        when(repositoryUnit.findById("UNI-01"))
            .thenReturn(Optional.of(unit));

        ResponseProductGetAll response =
            businessProduct.update("PROD-01", request);

        assertEquals("TOR-01", response.getCode());
        assertEquals(new BigDecimal("12.000"), response.getStock());

        verify(repositoryProduct).save(product);
    }

    @Test
    void changeStatusShouldDeactivateProduct() {
        EntityProduct product = createProduct();

        when(repositoryProduct.findById("PROD-01"))
            .thenReturn(Optional.of(product));

        ResponseMessage response =
            businessProduct.changeStatus("PROD-01", false);

        assertEquals("success", response.getType());
        assertFalse(product.getStatus());
        assertFalse(response.getListMessage().isEmpty());

        verify(repositoryProduct).save(product);
    }

    @Test
    void changeStatusShouldRejectNullStatus() {
        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> businessProduct.changeStatus("PROD-01", null)
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(repositoryProduct, never()).findById(any());
    }
}
