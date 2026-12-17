
package com.ferreteria.apiferreteria.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityCategory;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class RepositoryCategoryCustomImpl
        implements RepositoryCategoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<EntityCategory> search(
            String name,
            Boolean status) {

        CriteriaBuilder cb =
                entityManager.getCriteriaBuilder();

        CriteriaQuery<EntityCategory> query =
                cb.createQuery(EntityCategory.class);

        Root<EntityCategory> root =
                query.from(EntityCategory.class);

        List<Predicate> predicates = new ArrayList<>();

        // Filtro dinámico por nombre.
        if (name != null && !name.isBlank()) {

            predicates.add(
                cb.like(
                    cb.lower(root.<String>get("name")),
                    "%" + name.trim().toLowerCase(Locale.ROOT) + "%"
                )
            );
        }

        // Filtro dinámico por estado.
        if (status != null) {

            predicates.add(
                cb.equal(root.<Boolean>get("status"), status)
            );
        }

        query.where(
            predicates.toArray(new Predicate[0])
        );

        query.orderBy(
            cb.desc(root.get("createdAt"))
        );

        return entityManager
                .createQuery(query)
                .getResultList();
    }
}
