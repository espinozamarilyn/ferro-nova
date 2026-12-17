
package com.ferreteria.apiferreteria.business;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ferreteria.apiferreteria.dto.request.RequestProductInsert;
import com.ferreteria.apiferreteria.dto.response.ResponseMessage;
import com.ferreteria.apiferreteria.dto.response.ResponseProductGetAll;
import com.ferreteria.apiferreteria.entity.EntityBrand;
import com.ferreteria.apiferreteria.entity.EntityCategory;
import com.ferreteria.apiferreteria.entity.EntityProduct;
import com.ferreteria.apiferreteria.entity.EntityUnit;
import com.ferreteria.apiferreteria.repository.RepositoryBrand;
import com.ferreteria.apiferreteria.repository.RepositoryCategory;
import com.ferreteria.apiferreteria.repository.RepositoryProduct;
import com.ferreteria.apiferreteria.repository.RepositoryUnit;

@Service
public class BusinessProduct {

    private final RepositoryProduct repositoryProduct;
    private final RepositoryCategory repositoryCategory;
    private final RepositoryBrand repositoryBrand;
    private final RepositoryUnit repositoryUnit;

    public BusinessProduct(
            RepositoryProduct repositoryProduct,
            RepositoryCategory repositoryCategory,
            RepositoryBrand repositoryBrand,
            RepositoryUnit repositoryUnit) {

        this.repositoryProduct = repositoryProduct;
        this.repositoryCategory = repositoryCategory;
        this.repositoryBrand = repositoryBrand;
        this.repositoryUnit = repositoryUnit;
    }

    @Transactional(readOnly = true)
    public List<ResponseProductGetAll> getAll(
            String search,
            String idCategory,
            String idBrand,
            Boolean status,
            Boolean lowStock) {

        return repositoryProduct.search(
                search,
                idCategory,
                idBrand,
                status,
                lowStock
            )
            .stream()
            .map(ResponseProductGetAll::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public ResponseProductGetAll getById(String idProduct) {
        return ResponseProductGetAll.from(findProduct(idProduct));
    }

    @Transactional
    public ResponseProductGetAll insert(RequestProductInsert request) {

        String code = request.getCode().trim();

        if (repositoryProduct.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un producto con ese código."
            );
        }

        String barcode = normalize(request.getBarcode());

        if (barcode != null &&
                repositoryProduct.existsByBarcodeIgnoreCase(barcode)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un producto con ese código de barras."
            );
        }

        EntityProduct product = new EntityProduct();

        product.setIdProduct(UUID.randomUUID().toString());
        product.setCode(code);
        product.setBarcode(barcode);
        product.setName(request.getName().trim());
        product.setDescription(normalize(request.getDescription()));

        product.setPurchasePrice(request.getPurchasePrice());
        product.setSalePrice(request.getSalePrice());
        product.setMinStock(request.getMinStock());

        // El stock inicial se controla mediante inventario.
        product.setStock(BigDecimal.ZERO);
        product.setStatus(true);

        product.setCategory(findCategory(request.getIdCategory()));
        product.setBrand(findOptionalBrand(request.getIdBrand()));
        product.setUnit(findUnit(request.getIdUnit()));

        repositoryProduct.save(product);

        return ResponseProductGetAll.from(product);
    }

    @Transactional
    public ResponseProductGetAll update(
            String idProduct,
            RequestProductInsert request) {

        EntityProduct product = findProduct(idProduct);

        String code = request.getCode().trim();

        if (repositoryProduct.existsByCodeIgnoreCaseAndIdProductNot(
                code, idProduct)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El código ya pertenece a otro producto."
            );
        }

        String barcode = normalize(request.getBarcode());

        if (barcode != null &&
                repositoryProduct.existsByBarcodeIgnoreCaseAndIdProductNot(
                    barcode, idProduct)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El código de barras ya pertenece a otro producto."
            );
        }

        product.setCode(code);
        product.setBarcode(barcode);
        product.setName(request.getName().trim());
        product.setDescription(normalize(request.getDescription()));

        product.setPurchasePrice(request.getPurchasePrice());
        product.setSalePrice(request.getSalePrice());
        product.setMinStock(request.getMinStock());

        product.setCategory(findCategory(request.getIdCategory()));
        product.setBrand(findOptionalBrand(request.getIdBrand()));
        product.setUnit(findUnit(request.getIdUnit()));

        // No se modifica product.stock en una actualización.

        repositoryProduct.save(product);

        return ResponseProductGetAll.from(product);
    }

    @Transactional
    public ResponseMessage changeStatus(
            String idProduct,
            Boolean status) {

        if (status == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El estado del producto es obligatorio."
            );
        }

        EntityProduct product = findProduct(idProduct);
        product.setStatus(status);

        repositoryProduct.save(product);

        ResponseMessage response = new ResponseMessage();
        response.success();
        response.addMessage(
            status
                ? "Producto activado correctamente."
                : "Producto desactivado correctamente."
        );

        return response;
    }

    private EntityProduct findProduct(String idProduct) {
        return repositoryProduct.findById(idProduct)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "El producto solicitado no existe."
            ));
    }

    private EntityCategory findCategory(String idCategory) {

        EntityCategory category = repositoryCategory.findById(idCategory)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La categoría seleccionada no existe."
            ));

        if (!Boolean.TRUE.equals(category.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se puede utilizar una categoría desactivada."
            );
        }

        return category;
    }

    private EntityBrand findOptionalBrand(String idBrand) {

        if (idBrand == null || idBrand.isBlank()) {
            return null;
        }

        EntityBrand brand = repositoryBrand.findById(idBrand)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La marca seleccionada no existe."
            ));

        if (!Boolean.TRUE.equals(brand.getStatus())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se puede utilizar una marca desactivada."
            );
        }

        return brand;
    }

    private EntityUnit findUnit(String idUnit) {

        return repositoryUnit.findById(idUnit)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "La unidad de medida seleccionada no existe."
            ));
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
