package com.ferreteria.apiferreteria.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityUnit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class RepositoryUnitCustomImpl implements RepositoryUnitCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<EntityUnit> search(String name, String abbreviation) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<EntityUnit> query =
                cb.createQuery(EntityUnit.class);

        Root<EntityUnit> root = query.from(EntityUnit.class);

        List<Predicate> predicates = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            predicates.add(
                cb.like(
                    cb.lower(root.get("name")),
                    "%" + name.trim().toLowerCase() + "%"
                )
            );
        }

        if (abbreviation != null && !abbreviation.isBlank()) {
            predicates.add(
                cb.like(
                    cb.lower(root.get("abbreviation")),
                    "%" + abbreviation.trim().toLowerCase() + "%"
                )
            );
        }

        query.select(root)
             .where(predicates.toArray(new Predicate[0]))
             .orderBy(cb.asc(root.get("name")));

        return entityManager.createQuery(query).getResultList();
    }
}