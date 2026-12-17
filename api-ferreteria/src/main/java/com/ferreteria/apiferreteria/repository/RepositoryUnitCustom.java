package com.ferreteria.apiferreteria.repository;

import java.util.List;

import com.ferreteria.apiferreteria.entity.EntityUnit;

public interface RepositoryUnitCustom {

    List<EntityUnit> search(String name, String abbreviation);
}