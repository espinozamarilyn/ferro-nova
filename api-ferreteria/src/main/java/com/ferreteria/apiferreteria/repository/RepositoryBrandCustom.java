
package com.ferreteria.apiferreteria.repository;

import java.util.List;

import com.ferreteria.apiferreteria.entity.EntityBrand;

public interface RepositoryBrandCustom {

    List<EntityBrand> search(String name, Boolean status);
}
