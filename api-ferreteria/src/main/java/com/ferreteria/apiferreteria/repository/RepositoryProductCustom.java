
package com.ferreteria.apiferreteria.repository;

import java.util.List;

import com.ferreteria.apiferreteria.entity.EntityProduct;

public interface RepositoryProductCustom {

    List<EntityProduct> search(
        String search,
        String idCategory,
        String idBrand,
        Boolean status,
        Boolean lowStock
    );
}
