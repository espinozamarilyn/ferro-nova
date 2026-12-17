
package com.ferreteria.apiferreteria.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityBrand;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class RepositoryBrandCustomImpl
        implements RepositoryBrandCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<EntityBrand> search(
            String name,
            Boolean status) {

        CriteriaBuilder cb =
                entityManager.getCriteriaBuilder();

        CriteriaQuery<EntityBrand> query =
                cb.createQuery(EntityBrand.class);

        Root<EntityBrand> root =
                query.from(EntityBrand.class);

        List<Predicate> predicates = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            predicates.add(
                cb.like(
                    cb.lower(root.<String>get("name")),
                    "%" + name.trim().toLowerCase(Locale.ROOT) + "%"
                )
            );
        }

        if (status != null) {
            predicates.add(
                cb.equal(root.<Boolean>get("status"), status)
            );
        }

        query.where(predicates.toArray(new Predicate[0]));
        query.orderBy(cb.desc(root.get("createdAt")));

        return entityManager.createQuery(query).getResultList();
    }
}
