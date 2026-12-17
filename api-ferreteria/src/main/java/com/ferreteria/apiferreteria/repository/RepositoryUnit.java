package com.ferreteria.apiferreteria.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ferreteria.apiferreteria.entity.EntityUnit;

public interface RepositoryUnit
        extends JpaRepository<EntityUnit, String>, RepositoryUnitCustom {

    boolean existsByAbbreviationIgnoreCase(String abbreviation);

    boolean existsByAbbreviationIgnoreCaseAndIdUnitNot(
            String abbreviation,
            String idUnit
    );
}