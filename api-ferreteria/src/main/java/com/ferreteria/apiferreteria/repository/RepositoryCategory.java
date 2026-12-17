
package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityCategory;

@Repository
public interface RepositoryCategory
        extends JpaRepository<EntityCategory, String>,
                RepositoryCategoryCustom {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdCategoryNot(
            String name,
            String idCategory);
}
