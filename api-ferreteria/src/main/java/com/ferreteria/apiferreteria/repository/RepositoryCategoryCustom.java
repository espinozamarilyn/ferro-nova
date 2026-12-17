
package com.ferreteria.apiferreteria.repository;

import java.util.List;

import com.ferreteria.apiferreteria.entity.EntityCategory;

public interface RepositoryCategoryCustom {

    List<EntityCategory> search(
            String name,
            Boolean status);
}
