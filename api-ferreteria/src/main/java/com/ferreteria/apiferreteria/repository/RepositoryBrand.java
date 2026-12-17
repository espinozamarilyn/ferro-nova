
package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityBrand;

@Repository
public interface RepositoryBrand
        extends JpaRepository<EntityBrand, String>,
                RepositoryBrandCustom {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdBrandNot(
            String name,
            String idBrand);
}
