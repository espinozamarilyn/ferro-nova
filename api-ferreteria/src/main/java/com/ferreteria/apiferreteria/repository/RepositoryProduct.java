
package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityProduct;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface RepositoryProduct
        extends JpaRepository<EntityProduct, String>,
                RepositoryProductCustom {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM EntityProduct p WHERE p.idProduct = :idProduct")
	Optional<EntityProduct> findByIdForUpdate(
	    @Param("idProduct") String idProduct
	);
		
    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdProductNot(
        String code,
        String idProduct
    );

    boolean existsByBarcodeIgnoreCase(String barcode);

    boolean existsByBarcodeIgnoreCaseAndIdProductNot(
        String barcode,
        String idProduct
    );
}
