
package com.ferreteria.apiferreteria.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Repository;

import com.ferreteria.apiferreteria.entity.EntityProduct;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
public class RepositoryProductCustomImpl
        implements RepositoryProductCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<EntityProduct> search(
            String search,
            String idCategory,
            String idBrand,
            Boolean status,
            Boolean lowStock) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<EntityProduct> query =
            cb.createQuery(EntityProduct.class);

        Root<EntityProduct> root = query.from(EntityProduct.class);

        var category = root.join("category", JoinType.INNER);
        var brand = root.join("brand", JoinType.LEFT);
        var unit = root.join("unit", JoinType.INNER);

        List<Predicate> predicates = new ArrayList<>();

        if (search != null && !search.isBlank()) {

            String value = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

            predicates.add(
                cb.or(
                    cb.like(cb.lower(root.get("code")), value),
                    cb.like(cb.lower(root.get("name")), value),
                    cb.like(cb.lower(root.get("barcode")), value),
                    cb.like(cb.lower(category.get("name")), value),
                    cb.like(cb.lower(brand.get("name")), value)
                )
            );
        }

        if (idCategory != null && !idCategory.isBlank()) {
            predicates.add(
                cb.equal(category.get("idCategory"), idCategory)
            );
        }

        if (idBrand != null && !idBrand.isBlank()) {
            predicates.add(
                cb.equal(brand.get("idBrand"), idBrand)
            );
        }

        if (status != null) {
            predicates.add(
                cb.equal(root.get("status"), status)
            );
        }

        if (Boolean.TRUE.equals(lowStock)) {
            predicates.add(
                cb.lessThanOrEqualTo(
                    root.<BigDecimal>get("stock"),
                    root.<BigDecimal>get("minStock")
                )
            );
        }

        query.select(root)
            .distinct(true)
            .where(predicates.toArray(new Predicate[0]))
            .orderBy(cb.desc(root.get("createdAt")));

        return entityManager.createQuery(query).getResultList();
    }
}
